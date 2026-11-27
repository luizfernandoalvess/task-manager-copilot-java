package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldCreateTaskWhenInputIsValid(){when(repository.save(any(Task.class))).thenAnswer(invocation->invocation.getArgument(0));var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH));assertEquals("Estudar Copilot",result.title());assertEquals(TaskPriority.HIGH,result.priority());ArgumentCaptor<Task> savedTask=ArgumentCaptor.forClass(Task.class);verify(repository).save(savedTask.capture());assertEquals(TaskPriority.HIGH,savedTask.getValue().getPriority());}
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE,TaskPriority.HIGH));assertEquals(TaskStatus.DONE,result.status());assertEquals("Título novo",result.title());assertEquals(TaskPriority.HIGH,result.priority());}
}
