package br.edu.taskmanager.controller;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.taskmanager.dto.TaskRequest;
import br.edu.taskmanager.dto.TaskResponse;
import br.edu.taskmanager.entity.TaskPriority;
import br.edu.taskmanager.entity.TaskStatus;
import br.edu.taskmanager.exception.GlobalExceptionHandler;
import br.edu.taskmanager.repository.TaskRepository;
import br.edu.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TaskControllerTest {
    private MockMvc mockMvc;
    private RecordingTaskService service;

    @BeforeEach
    void setup() {
        service = new RecordingTaskService();
        mockMvc = standaloneSetup(new TaskController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldRejectTaskWhenPriorityIsMissing() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Copilot","description":"Laboratório","status":"PENDING"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.priority").exists());

        assertNull(service.lastRequest);
    }

    @Test
    void shouldRejectTaskWhenPriorityIsUnknown() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Copilot","description":"Laboratório","status":"PENDING","priority":"URGENT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("JSON inválido"));

        assertNull(service.lastRequest);
    }

    @Test
    void shouldCreateTaskWithPriority() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Copilot","description":"Laboratório","status":"PENDING","priority":"HIGH"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.priority").value("HIGH"));

        assertNotNull(service.lastRequest);
        assertEquals(TaskPriority.HIGH, service.lastRequest.priority());
    }

    private static class RecordingTaskService extends TaskService {
        private TaskRequest lastRequest;

        RecordingTaskService() {
            super(mock(TaskRepository.class));
        }

        @Override
        public TaskResponse create(TaskRequest request) {
            lastRequest = request;
            return new TaskResponse(1L, request.title(), request.description(), request.status(), request.priority());
        }
    }
}
