package egovframework.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * [wclee 2026-12-06] Spring Security 설정 (2단계)
 * - 어떤 URL을 로그인 없이 허용하고, 어떤 URL에 로그인을 요구할지 정의
 * - 로그인 화면은 아직 Spring 기본 화면(/login) 사용 → 3단계에서 내 화면으로 교체 예정
 *
 * 예) http://localhost:8080/css/egovframe.css  → 로그인 없이 열림 (permitAll)
 * 예) http://localhost:8080/egovSampleList.do  → 로그인 화면으로 이동 (authenticated)
 * 예) http://localhost:8080/logout             → 로그아웃 후 /login?logout 으로 이동
 */
@Configuration
@EnableWebSecurity
public class EgovConfigSecurity {

	/**
	 * [wclee 2026-12-06] 보안 필터 체인 등록
	 * - 위에서부터 순서대로 검사하므로 permitAll 규칙을 먼저, anyRequest()는 마지막에 둔다
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// [wclee 2026-12-06] URL별 접근 권한
			.authorizeHttpRequests(auth -> auth
				// 정적 리소스(css, js, 이미지, 폰트)와 에러 페이지는 로그인 없이 허용
				// 예) /css/common/common.css, /img/egovframework/egovframe_logo.svg, /error/403.html
				.requestMatchers("/css/**", "/js/**", "/img/**", "/fonts/**", "/error/**", "/error").permitAll()
				// 그 외 모든 요청은 로그인 필요
				// 예) /, /egovSampleList.do, /addSampleView.do
				.anyRequest().authenticated()
			)
			// [wclee 2026-12-06] 폼 로그인 - 내가 만든 로그인 화면 사용 (3단계)
			.formLogin(form -> form
				// 로그인 화면 주소 → EgovLoginController 의 GET /login.do
				// 예) 로그인 안 한 상태로 /egovSampleList.do 접속 → /login.do 로 이동
				.loginPage("/login.do")
				// 아이디/비밀번호 검사 주소 → login.html 의 th:action 과 같아야 함
				// 예) POST /login.do (username=admin, password=1234)
				.loginProcessingUrl("/login.do")
				// 로그인 성공 시 이동 (true = 항상 이 화면으로)
				// 예) 로그인 성공 → /egovSampleList.do
				.defaultSuccessUrl("/egovSampleList.do", true)
				// 로그인 실패 시 이동
				// 예) 비밀번호 틀림 → /login.do?error
				.failureUrl("/login.do?error")
				// 로그인 화면은 누구나 접근 가능 (안 하면 무한 리다이렉트)
				.permitAll()
			)
			// [wclee 2026-12-06] 로그아웃 - 성공 시 내 로그인 화면으로 이동
			// 예) /logout → 세션 삭제 → /login.do?logout
			.logout(logout -> logout
				.logoutSuccessUrl("/login.do?logout")
				.permitAll()
			);

		return http.build();
	}
}