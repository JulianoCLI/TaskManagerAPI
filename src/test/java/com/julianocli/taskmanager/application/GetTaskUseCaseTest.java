package com.julianocli.taskmanager.application;

import com.julianocli.taskmanager.domain.Task;
import com.julianocli.taskmanager.domain.TaskId;
import com.julianocli.taskmanager.domain.TaskNotFoundException;
import com.julianocli.taskmanager.infrastructure.repository.InMemoryTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetTaskUseCaseTest {

    private InMemoryTaskRepository repository;
    private GetTaskUseCase listUseCase;
    private GetTaskByIdUseCase byIdUseCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        listUseCase = new GetTaskUseCase(repository);
        byIdUseCase = new GetTaskByIdUseCase(repository);
    }

    @Test
    void should_return_empty_list_when_there_is_no_task() {
        assertThat(listUseCase.execute()).isEmpty();
    }

    @Test
    void should_list_all_saved_tasks() {
        repository.save(new Task("Primeira", Optional.empty()));
        repository.save(new Task("Segunda", Optional.of("com descricao")));

        var output = listUseCase.execute();

        assertThat(output).hasSize(2);
        assertThat(output).extracting("title").containsExactlyInAnyOrder("Primeira", "Segunda");
    }

    @Test
    void should_find_task_by_id() {
        var saved = repository.save(new Task("Buscar esta", Optional.of("detalhe")));

        var output = byIdUseCase.execute(saved.getId());

        assertThat(output.title()).isEqualTo("Buscar esta");
        assertThat(output.description()).contains("detalhe");
    }

    @Test
    void should_fail_when_id_is_unknown() {
        var unknownId = new TaskId();

        assertThatThrownBy(() -> byIdUseCase.execute(unknownId))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
