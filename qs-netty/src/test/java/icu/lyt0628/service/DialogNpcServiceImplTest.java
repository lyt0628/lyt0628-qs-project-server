
package icu.lyt0628.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DialogNpcServiceImplTest {
//
//    @Mock
//    private DialogNodeRepo dialogRepository;
//
//    @InjectMocks
//    private DialogServiceImpl dialogService;
//
//    @Test
//    public void testGetDialogNode() {
//        DialogNode mockNode = new DialogNode("1",
//                new NPCLine("n1", "Hello"),
//                List.of(new DialogOption("o1", "Option1")),
//                "npc1", List.of("2"));
//
//        when(dialogRepository.findById("1")).thenReturn(Mono.just(mockNode));
//
//        Mono<DialogNode> result = dialogService.getDialogNode("1");
//
//        StepVerifier.create(result)
//                .expectNextMatches(node -> node.getId().equals("1"))
//                .verifyComplete();
//    }
//
//    @Test
//    public void testGetDialogByRootId() {
//        DialogNode root = new DialogNode("1",
//                new NPCLine("n1", "Root"),
//                List.of(new DialogOption("o1", "Option1")),
//                "npc1", List.of("2"));
//
//        DialogNode child = new DialogNode("2",
//                new NPCLine("n2", "Child"),
//                List.of(new DialogOption("o2", "Option2")),
//                "npc1", List.of());
//
//        // 先mock查找根节点的行为
//        when(dialogRepository.findById("1")).thenReturn(Mono.just(root));
//        // 再mock查找所有节点的行为
//        when(dialogRepository.findAllById(Arrays.asList("1", "2")))
//                .thenReturn(Flux.just(root, child));
//
//        Flux<DialogNode> result = dialogService.getDialogByRootId("1");
//
//        StepVerifier.create(result)
//                .expectNext(root)  // 验证第一个节点是root
//                .expectNext(child) // 验证第二个节点是child
//                .verifyComplete();
//    }

}
