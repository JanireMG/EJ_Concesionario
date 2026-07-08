package com.ipartek.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Autowired
	private JwtRequestFilter jwtRequestFilter;

	@Bean
	@Order(1)
	public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {

		http.securityMatcher("/api/v1/**").csrf(csrf -> csrf.disable())
				.sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/v1/auth/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/v1/coches/**").permitAll()
						.anyRequest().authenticated())
				.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {

		http
		.authenticationProvider(authenticationProvider(null))
		.csrf(csrf -> csrf.disable())

		.authorizeHttpRequests(auth -> auth
			.requestMatchers(
				"/",
				"/login",
				"/register",
				"/styles/**",
				"/img/**",
				"/images/**",
				"/js/**",
				"/webjars/**",
				"/favicon.ico",
				"/v3/api-docs/**",
				"/swagger-ui/**",
				"/swagger-ui.html",
				"/swagger-ui/index.html",
				"/v3/api-docs.yaml"
			).permitAll()
			.requestMatchers("/backup/**").hasRole("ADMIN")
			.anyRequest().authenticated()
		)
						.exceptionHandling(ex -> ex.accessDeniedPage("/403"))
						.formLogin(form -> form
							.loginPage("/login")
							.loginProcessingUrl("/perform_login")
							.permitAll()
						)
			.logout(logout -> logout.logoutSuccessUrl("/login?logout"));

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(UsuarioService usuarioServ) {

		return username -> {

			Usuario u = usuarioServ.findByUsername(username);

			if (u == null) {
				throw new UsernameNotFoundException("Usuario no encontrado");
			}

			return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
					.password(u.getPassword()).authorities("ROLE_" + u.getRole()) 
					.build();
		};
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider(UsuarioService usuarioServ) {
		DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
		auth.setUserDetailsService(userDetailsService(usuarioServ));
		auth.setPasswordEncoder(passwordEncoder());
		return auth;
	}
}