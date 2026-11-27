package br.edu.taskmanager.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.taskmanager.entity.Task;
import br.edu.taskmanager.entity.TaskPriority;
import br.edu.taskmanager.entity.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TaskRepositoryTest {
    @Autowired
    private TaskRepository repository;

    @Test
    void shouldPersistTaskPriority() {
        Task saved = repository.saveAndFlush(
                new Task("Persistir prioridade", "Teste H2", TaskStatus.PENDING, TaskPriority.MEDIUM));

        Task reloaded = repository.findById(saved.getId()).orElseThrow();

        assertEquals(TaskPriority.MEDIUM, reloaded.getPriority());
    }
}
