package com.julianocli.taskmanager.domain;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskTest {

    @Test
    void should_start_as_pending_with_generated_id() {
        var task = new Task("Nova tarefa", Optional.empty());

        assertThat(task.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(task.getId()).isNotNull();
        assertThat(task.getId().id()).isNotNull();
    }

    @Test
    void should_reject_null_title() {
        assertThatThrownBy(() -> new Task(null, Optional.empty()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title must not be null");
    }

    @Test
    void update_should_apply_only_present_fields() {
        var task = new Task("Original", Optional.of("Descricao"));

        task.update(Optional.of("Alterado"), Optional.empty(), Optional.empty());

        assertThat(task.getTitle()).isEqualTo("Alterado");
        assertThat(task.getDescription()).contains("Descricao");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void update_should_change_status() {
        var task = new Task("Original", Optional.empty());

        task.update(Optional.empty(), Optional.empty(), Optional.of(TaskStatus.IN_PROGRESS));

        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void task_id_should_reject_null_uuid() {
        assertThatThrownBy(() -> new TaskId((UUID) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Id must not be null");
    }

    @Test
    void not_found_exception_should_mention_the_id() {
        var id = new TaskId();

        var exception = new TaskNotFoundException(id);

        assertThat(exception.getMessage()).contains(id.id().toString());
    }
}
