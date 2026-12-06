package egovframework.example.login.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * [wclee 2026-12-06] 로그인 화면 컨트롤러 (3단계)
 * - 로그인 "화면"만 보여주는 역할
 * - 아이디/비밀번호 검사(POST /login.do)는 Spring Security 가 처리하므로 여기서 만들지 않는다
 *
 * 예) GET /login.do         → templates/thymeleaf/login/login.html 표시
 * 예) GET /login.do?error   → 같은 화면 + 실패 메시지
 * 예) GET /login.do?logout  → 같은 화면 + 로그아웃 메시지
 */
@Controller
public class EgovLoginController {

	/**
	 * [wclee 2026-12-06] 로그인 화면 이동
	 * - "login/login" → classpath:/templates/thymeleaf/ + login/login + .html
	 */
	@GetMapping("/login.do")
	public String loginView() {
		return "login/login";
	}
}