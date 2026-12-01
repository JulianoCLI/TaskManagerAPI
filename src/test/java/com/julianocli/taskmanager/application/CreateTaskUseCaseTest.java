package com.julianocli.taskmanager.application;

import com.julianocli.taskmanager.application.input.CreateTaskInput;
import com.julianocli.taskmanager.domain.TaskStatus;
import com.julianocli.taskmanager.infrastructure.repository.InMemoryTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateTaskUseCaseTest {

    private InMemoryTaskRepository repository;
    private CreateTaskUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        useCase = new CreateTaskUseCase(repository);
    }

    @Test
    void should_create_task_with_pending_status() {
        var output = useCase.execute(new CreateTaskInput("Passar na padaria", Optional.of("Comprar pao")));

        assertThat(output.id()).isNotBlank();
        assertThat(output.title()).isEqualTo("Passar na padaria");
        assertThat(output.description()).contains("Comprar pao");
        assertThat(output.status()).isEqualTo(TaskStatus.PENDING.name());
    }

    @Test
    void should_persist_created_task_in_repository() {
        var output = useCase.execute(new CreateTaskInput("Estudar Java", Optional.empty()));

        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findAll().getFirst().getId().id()).hasToString(output.id());
    }

    @Test
    void should_create_task_without_description() {
        var output = useCase.execute(new CreateTaskInput("Sem descricao", Optional.empty()));

        assertThat(output.description()).isEmpty();
    }

    @Test
    void should_reject_null_title() {
        var input = new CreateTaskInput(null, Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title must not be null");
    }
}
