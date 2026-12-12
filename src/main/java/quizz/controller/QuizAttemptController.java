package quizz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import quizz.dto.quizattempt.QuizAttemptDto;
import quizz.dto.quizattempt.QuizAttemptRandomRequestDto;
import quizz.security.PlayerPrincipal;
import quizz.service.interfaces.QuizAttemptService;

@RestController
@RequestMapping("/quiz-attempts")
@Tag(name = "Quiz Attempt Management", description = "Endpoints for quiz attempt")
@RequiredArgsConstructor
public class QuizAttemptController {
    private final QuizAttemptService quizAttemptService;

    @PostMapping("/{quizId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create quiz attempt", description = "Endpoint to create quiz attempt")
    @PreAuthorize("hasAnyRole('USER', 'GUEST')")
    public QuizAttemptDto createQuizAttempt(
            @PathVariable Long quizId,
            @AuthenticationPrincipal PlayerPrincipal playerPrincipal) {
        return quizAttemptService.createQuizAttempt(quizId,
                playerPrincipal.identity());
    }

    @PostMapping("/random-quiz")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create quiz attempt", description = "Endpoint to create quiz attempt")
    @PreAuthorize("hasAnyRole('USER', 'GUEST')")
    public QuizAttemptDto createQuizAttemptWithRandomQuestions(
            @Valid @RequestBody QuizAttemptRandomRequestDto quizAttemptRandomRequestDto,
            @AuthenticationPrincipal PlayerPrincipal playerPrincipal) {
        return quizAttemptService.createQuizAttemptWithRandomQuestions(quizAttemptRandomRequestDto,
                playerPrincipal.identity());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get quiz attempt", description = "Endpoint to get quiz attempt by id")
    @PreAuthorize("hasAnyRole('USER', 'GUEST')")
    public QuizAttemptDto getQuizAttempt(
            @PathVariable Long id,
            @AuthenticationPrincipal PlayerPrincipal playerPrincipal) {
        return quizAttemptService.getQuizAttempt(id, playerPrincipal.identity());
    }

    @PutMapping("/{id}/finish")
    @Operation(summary = "Change quiz attempt status",
            description = "Endpoint to change quiz attempt status")
    @PreAuthorize("hasAnyRole('USER', 'GUEST')")
    public QuizAttemptDto finishQuizAttempt(
            @PathVariable Long id,
            @AuthenticationPrincipal PlayerPrincipal playerPrincipal) {
        return quizAttemptService.finishQuizAttempt(id, playerPrincipal.identity());
    }
}
