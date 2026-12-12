package quizz.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import quizz.config.JwtUtil;
import quizz.config.SecurityConfig;
import quizz.dto.answerattempt.AnswerAttemptDto;
import quizz.dto.answerattempt.AnswerAttemptRequestDto;
import quizz.exception.EntityNotFoundException;
import quizz.repository.GuestUserRepository;
import quizz.repository.UserRepository;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerPrincipal;
import quizz.security.PlayerType;
import quizz.service.CustomUserDetailsService;
import quizz.service.interfaces.AnswerAttemptService;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AnswerAttemptController.class)
@Import(SecurityConfig.class)
public class AnswerAttemptControllerTest {
    private static final Long ID = 1L;
    private static final Long INVALID_ID = 2L;
    private static final String USERNAME = "test@test.com";
    private static final PlayerIdentity PLAYER_IDENTITY =
            new PlayerIdentity(ID, PlayerType.USER);

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AnswerAttemptService answerAttemptService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private GuestUserRepository guestUserRepository;

    @Test
    void createAnswerAttempt_ValidAnswerAttemptRequestDto_ReturnsStatusCreated() throws Exception {
        //given
        AnswerAttemptRequestDto answerAttemptRequestDto = new AnswerAttemptRequestDto();
        answerAttemptRequestDto.setQuizAttemptId(ID);
        answerAttemptRequestDto.setAnswerId(ID);
        AnswerAttemptDto expected = createAnswerAttemptDto();

        when(answerAttemptService.createAnswerAttempt(answerAttemptRequestDto, PLAYER_IDENTITY))
                .thenReturn(expected);

        //when & then
        MvcResult result = mockMvc.perform(post("/quiz-attempts/answers/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(answerAttemptRequestDto))
                        .with(user(createPlayerPrincipal())))
                .andExpect(status().isCreated())
                .andReturn();
        String json = result.getResponse().getContentAsString();
        AnswerAttemptDto actual = objectMapper.readValue(json, AnswerAttemptDto.class);

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void createAnswerAttempt_InvalidAnswerAttemptRequestDto_ReturnsStatusBadRequest()
            throws Exception {
        //given
        AnswerAttemptRequestDto answerAttemptRequestDto = new AnswerAttemptRequestDto();

        //when & then
        mockMvc.perform(post("/quiz-attempts/answers/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(answerAttemptRequestDto))
                        .with(user(createPlayerPrincipal())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = USERNAME, roles = "InvalidRole")
    void createAnswerAttempt_InvalidRole_ReturnsForbidden() throws Exception {
        //given
        AnswerAttemptRequestDto answerAttemptRequestDto = new AnswerAttemptRequestDto();
        answerAttemptRequestDto.setQuizAttemptId(ID);
        answerAttemptRequestDto.setAnswerId(ID);

        //when & then

        mockMvc.perform(post("/quiz-attempts/answers/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(answerAttemptRequestDto)))
                .andExpect(status().isForbidden());
    }


    @Test
    void getListOfAnswerAttempts_ValidIDAndUsername_ReturnsOk() throws Exception {
        // given
        AnswerAttemptDto answerAttemptDto = createAnswerAttemptDto();
        List<AnswerAttemptDto> list = new ArrayList<>();
        list.add(answerAttemptDto);

        when(answerAttemptService.getAnswerAttemptsByQuizAttemptId(ID, PLAYER_IDENTITY))
                .thenReturn(list);

        // when & then
        mockMvc.perform(get("/quiz-attempts/answers/{quizAttemptId}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(createPlayerPrincipal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quizAttemptId")
                        .value(answerAttemptDto.getQuizAttemptId()));
    }

    @Test
    void getListOfAnswerAttempts_EmptyList_ReturnsOk() throws Exception {
        // given
        when(answerAttemptService.getAnswerAttemptsByQuizAttemptId(ID, PLAYER_IDENTITY))
                .thenReturn(List.of());

        // when & then
        mockMvc.perform(get("/quiz-attempts/answers/{quizAttemptId}", ID)
                        .with(user(createPlayerPrincipal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = USERNAME, roles = "InvalidRole")
    void getListOfAnswerAttempts_InvalidRole_ReturnsForbidden() throws Exception {
        //when & then
        mockMvc.perform(get("/quiz-attempts/answers/{quizAttemptId}", ID)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getListOfAnswerAttempts_InvalidId_ReturnsNotFound() throws Exception {
        //given
        when(answerAttemptService.getAnswerAttemptsByQuizAttemptId(INVALID_ID, PLAYER_IDENTITY))
                .thenThrow(new EntityNotFoundException(""));

        //when & then
        mockMvc.perform(get("/quiz-attempts/answers/{quizAttemptId}", INVALID_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .with(user(createPlayerPrincipal())))
                .andExpect(status().isNotFound());
    }

    private AnswerAttemptDto createAnswerAttemptDto() {
        AnswerAttemptDto answerAttemptDto = new AnswerAttemptDto();
        answerAttemptDto.setCorrectAnswerIds(List.of());
        answerAttemptDto.setAnswerId(ID);
        answerAttemptDto.setCorrectAnswer(false);
        answerAttemptDto.setId(ID);
        answerAttemptDto.setFeedback("Basic feedback");
        answerAttemptDto.setQuizAttemptId(ID);
        answerAttemptDto.setQuestionId(ID);
        return answerAttemptDto;
    }

    private PlayerPrincipal createPlayerPrincipal() {
        org.springframework.security.core.userdetails.UserDetails userDetails =
                org.springframework.security.core.userdetails.User.withUsername(USERNAME)
                        .password("password")
                        .roles("USER")
                        .build();
        return new PlayerPrincipal(PLAYER_IDENTITY, userDetails);
    }
}
