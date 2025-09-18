package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.dialog.Dialog;
import icu.lyt0628.qs.model.dialog.DialogNode;
import icu.lyt0628.qs.repo.DialogNodeRepo;
import icu.lyt0628.qs.repo.DialogRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class DialogServiceImpl implements DialogService {
    private final DialogRepo dialogRepo;
    private final DialogNodeRepo dialogNodeRepo;

    public DialogServiceImpl(DialogRepo dialogRepo, DialogNodeRepo dialogNodeRepo) {
        this.dialogRepo = dialogRepo;
        this.dialogNodeRepo = dialogNodeRepo;
    }

    /**
     * 递归遍历邻接表构建对话节点
     */
    @Override
    public Flux<DialogNode> getDialogNodesRecursively(String rootId) {
        return dialogNodeRepo.findById(rootId)
                .expand(node -> Flux.fromIterable(node.getAdjacentNodeIds())
                        .flatMap(dialogNodeRepo::findById));
    }


    @Override
    public Mono<Dialog> getDialogDeep(String dialogId) {
        return dialogRepo.findByRid(dialogId)
                .flatMap(dialog -> getDialogNodesRecursively(dialog.getRootNodeId())
                        .collectList()
                        .map(l->{
                            dialog.setDialogNodes(l);
                            return dialog;
                        }));
    }


}
