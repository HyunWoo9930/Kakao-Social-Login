spring:
  application:
    name: oauth-demo

  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  h2:
    console:
      enabled: true

  security:
    oauth2:
      client:
        registration:
          kakao:
            client-id: #내카카오클라이언트id
            client-secret: #내카카오클라이언트시크릿
            redirect-uri: "http://localhost:8080/login/oauth2/code/kakao"
            authorization-grant-type: authorization_code
            client-name: Kakao
            scope:
              - profile_nickname
              - account_email
            client-authentication-method: client_secret_post

          google:
            client-id: #내구글클라이언트id-공유가 안돼서 한글로 적음
            client-secret: #내구글클라이언트시크릿
            redirect-uri: http://localhost:8080/login/oauth2/code/google
            scope:
              - profile
              - email
              -
        provider:
          kakao:
            authorization-uri: https://kauth.kakao.com/oauth/authorize
            token-uri: https://kauth.kakao.com/oauth/token
            user-info-uri: https://kapi.kakao.com/v2/user/me
            user-name-attribute: id

jwt:
  access:
    header: Authorization
    expiration: 3600000     # 1시간
  refresh:
    header: X-Refresh-Token
    expiration: 5259400000  # 2달
  secretKey: vTfT4bFjiaZWnjeikZXutfgX+LmLRB4iP5AN+FUWpTeqGDXgQbXDhYd9j5BA3DcDuyfGp+leNDtiJl2ilmxRjA==

logging:
  level:
    com.example.oauth: DEBUG
    org.springframework.security: TRACE
