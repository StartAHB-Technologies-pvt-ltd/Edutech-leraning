package com.edutech.learning;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.edutech.learning.client.UserClient;
import com.edutech.learning.client.UserClientConfiguration;
import com.edutech.learning.repository.CourseRepository;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EdutechLearningApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CourseRepository courseRepository;

	@Value("${security.jwt.secret}")
	private String jwtSecret;

	@MockitoBean
	private UserClient userClient;

	@Test
	void contextLoads() {
	}

	@Test
	void anonymousRequestCannotCreateCourse() throws Exception {
		long coursesBeforeRequest = courseRepository.count();

		mockMvc.perform(post("/api/courses")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "categoryId": 1,
						  "title": "API-created course",
						  "level": "BEGINNER"
						}
						"""))
				.andExpect(status().isUnauthorized());

		assertThat(courseRepository.count()).isEqualTo(coursesBeforeRequest);
	}

	@Test
	void instructorCanCreateCourseAndIsAssignedAsOwner() throws Exception {
		long coursesBeforeRequest = courseRepository.count();
		when(userClient.getUserByEmail("instructor@example.com"))
				.thenReturn(new UserClient.UserInfoResponse(42L, "instructor@example.com", "INSTRUCTOR"));

		mockMvc.perform(post("/api/courses")
				.header("Authorization", "Bearer " + createToken("instructor@example.com"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "categoryId": 1,
						  "title": "Instructor-owned course",
						  "level": "BEGINNER"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.instructorId").value(42));

		assertThat(courseRepository.count()).isEqualTo(coursesBeforeRequest + 1);
	}

	@Test
	void nonInstructorCannotCreateCourse() throws Exception {
		long coursesBeforeRequest = courseRepository.count();
		when(userClient.getUserByEmail("student@example.com"))
				.thenReturn(new UserClient.UserInfoResponse(7L, "student@example.com", "STUDENT"));

		mockMvc.perform(post("/api/courses")
				.header("Authorization", "Bearer " + createToken("student@example.com"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "categoryId": 1,
						  "title": "Student course",
						  "level": "BEGINNER"
						}
						"""))
				.andExpect(status().isForbidden());

		assertThat(courseRepository.count()).isEqualTo(coursesBeforeRequest);
	}

	@Test
	void invalidBearerTokenCannotCreateCourse() throws Exception {
		mockMvc.perform(post("/api/courses")
				.header("Authorization", "Bearer invalid-token")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userLookupForwardsTheAuthenticatedBearerToken() {
		Jwt jwt = Jwt.withTokenValue("signed-token")
				.header("alg", "HS256")
				.subject("instructor@example.com")
				.build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
		RequestTemplate requestTemplate = new RequestTemplate();

		try {
			new UserClientConfiguration().bearerTokenRelay().apply(requestTemplate);

			assertThat(requestTemplate.headers().get(HttpHeaders.AUTHORIZATION))
					.containsExactly("Bearer signed-token");
		} finally {
			SecurityContextHolder.clearContext();
		}
	}

	@Test
	void otherAnonymousRequestsStillRequireAuthentication() throws Exception {
		mockMvc.perform(get("/api/courses"))
				.andExpect(status().isUnauthorized());
	}

	private String createToken(String email) {
		SecretKeySpec secretKey = new SecretKeySpec(Base64.getDecoder().decode(jwtSecret), "HmacSHA256");
		JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(email)
				.claim("email", email)
				.issuedAt(now)
				.expiresAt(now.plusSeconds(300))
				.build();
		return encoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
	}

}
