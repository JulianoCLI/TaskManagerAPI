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

class DeleteTaskUseCaseTest {

    private InMemoryTaskRepository repository;
    private DeleteTaskUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        useCase = new DeleteTaskUseCase(repository);
    }

    @Test
    void should_delete_existing_task() {
        var saved = repository.save(new Task("Remover depois", Optional.empty()));

        useCase.execute(saved.getId());

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void should_fail_when_task_does_not_exist() {
        var unknownId = new TaskId();

        assertThatThrownBy(() -> useCase.execute(unknownId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void should_not_affect_other_tasks() {
        var first = repository.save(new Task("Primeira", Optional.empty()));
        var second = repository.save(new Task("Segunda", Optional.empty()));

        useCase.execute(first.getId());

        assertThat(repository.findById(second.getId())).isPresent();
        assertThat(repository.findAll()).hasSize(1);
    }
}
