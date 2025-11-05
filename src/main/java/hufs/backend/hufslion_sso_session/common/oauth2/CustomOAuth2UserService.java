package hufs.backend.hufslion_sso_session.common.oauth2;

import java.util.Collections;
import java.util.Optional;


import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import hufs.backend.hufslion_sso_session.member.entity.Member;
import hufs.backend.hufslion_sso_session.member.repository.MemberRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Transactional
@Slf4j
public class CustomOAuth2UserService
	implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

	private final MemberRepository memberRepository;
	private final HttpSession httpSession;

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

		log.info("=================================");
		log.info("=== OAuth2 로그인 시작 ===");
		log.info("=================================");

		OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
		OAuth2User oAuth2User = delegate.loadUser(userRequest);

		// 현재 로그인 진행 중인 서비스를 구분하는 코드 (네이버 로그인인지 구글 로그인인지 구분)
		String registrationId = userRequest.getClientRegistration().getRegistrationId();
		log.info("소셜 제공자: {}", registrationId);

		String userNameAttributeName = userRequest.getClientRegistration().getProviderDetails()
			.getUserInfoEndpoint().getUserNameAttributeName();
		log.info("userNameAttributeName: {}", userNameAttributeName);
		log.info("=== 소셜 원본 응답 ===");
		log.info("전체 Attributes: {}", oAuth2User.getAttributes());

		// OAuth2UserService를 통해 가져온 OAuthUser의 attribute를 담을 클래스 ( 네이버 등 다른 소셜 로그인도 이 클래스 사용)
		OAuthAttributes attributes = OAuthAttributes.of(registrationId, userNameAttributeName,
			oAuth2User.getAttributes());

		log.info("=== 파싱된 사용자 정보 ===");
		log.info("Name: {}", attributes.getName());
		log.info("Email: {}", attributes.getEmail());
		log.info("ProfileImage: {}", attributes.getProfileImage());
		log.info("SocialProvider: {}", attributes.getSocialProvider());
		log.info("SocialId: {}", attributes.getSocialId());

		Member member = saveOrUpdate(attributes);
		log.info("최종 사용자 엔티티 - ID: {}, Email: {}", member.getId(), member.getEmail());
		log.info("=== OAuth2 로그인 완료 ===");

		return new DefaultOAuth2User(
			Collections.singleton(new SimpleGrantedAuthority(member.getOauthId())),
			attributes.getAttributes(),
			attributes.getNameAttributeKey());
	}

	private Member saveOrUpdate(OAuthAttributes attributes) {
        String oauthKey = attributes.getSocialProvider() + "_" + attributes.getSocialId();

        // 1) oauthId로 먼저 찾고
        // 2) 없으면 email로도 찾아서 기존 회원이면 그 레코드 업데이트
        return memberRepository.findByOauthId(oauthKey)
                .or(() -> {
                    String email = attributes.getEmail();
                    return (email == null || email.isBlank())
                            ? Optional.empty()
                            : memberRepository.findByEmail(email);
                })
                .map(entity -> {
                    // 필요한 필드만 안전하게 갱신
                    if (entity.getOauthId() == null || !oauthKey.equals(entity.getOauthId())) {
                        entity.updateOauthId(oauthKey);
                    }
                    if (attributes.getName() != null) {
                        entity.update(attributes.getName());
                    }
                    if (attributes.getEmail() != null && !attributes.getEmail().isBlank()) {
                        entity.changeEmail(attributes.getEmail());
                    }
                    return memberRepository.save(entity);
                })
                .orElseGet(() -> memberRepository.save(attributes.toEntity()));
    }
}