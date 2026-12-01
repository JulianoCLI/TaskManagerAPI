package com.julianocli.taskmanager.application;

import com.julianocli.taskmanager.application.input.UpdateTaskInput;
import com.julianocli.taskmanager.domain.Task;
import com.julianocli.taskmanager.domain.TaskId;
import com.julianocli.taskmanager.domain.TaskNotFoundException;
import com.julianocli.taskmanager.domain.TaskStatus;
import com.julianocli.taskmanager.infrastructure.repository.InMemoryTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UpdateTaskUseCaseTest {

    private InMemoryTaskRepository repository;
    private UpdateTaskUseCase useCase;
    private Task existing;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        useCase = new UpdateTaskUseCase(repository);
        existing = repository.save(new Task("Titulo original", Optional.of("Descricao original")));
    }

    @Test
    void should_update_status_only() {
        var input = new UpdateTaskInput(Optional.empty(), Optional.empty(), Optional.of(TaskStatus.COMPLETED));

        var output = useCase.execute(existing.getId(), input);

        assertThat(output.status()).isEqualTo(TaskStatus.COMPLETED.name());
        assertThat(output.title()).isEqualTo("Titulo original");
        assertThat(output.description()).contains("Descricao original");
    }

    @Test
    void should_update_title_and_description() {
        var input = new UpdateTaskInput(Optional.of("Novo titulo"), Optional.of("Nova descricao"), Optional.empty());

        var output = useCase.execute(existing.getId(), input);

        assertThat(output.title()).isEqualTo("Novo titulo");
        assertThat(output.description()).contains("Nova descricao");
        assertThat(output.status()).isEqualTo(TaskStatus.PENDING.name());
    }

    @Test
    void should_keep_task_unchanged_when_no_field_is_provided() {
        var input = new UpdateTaskInput(Optional.empty(), Optional.empty(), Optional.empty());

        var output = useCase.execute(existing.getId(), input);

        assertThat(output.title()).isEqualTo("Titulo original");
        assertThat(output.description()).contains("Descricao original");
        assertThat(output.status()).isEqualTo(TaskStatus.PENDING.name());
    }

    @Test
    void should_fail_when_task_does_not_exist() {
        var unknownId = new TaskId();
        var input = new UpdateTaskInput(Optional.of("Qualquer"), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> useCase.execute(unknownId, input))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("not found");
    }
}
