package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.*;
import icu.lyt0628.qs.repo.DialogRepo;
import icu.lyt0628.qs.repo.DialogNodeRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 因为希望的工作步骤可可拆解的零散步骤，所以不会出现
 */
@Slf4j
@Service
public class DialogServiceImpl implements DialogService {

    private final DialogRepo dialogRepo;
    private final DialogNodeRepo nodeRepo;

    public DialogServiceImpl(DialogRepo dialogRepo, DialogNodeRepo nodeRepo) {
//        this.entityTemplate = entityTemplate;
        this.dialogRepo = dialogRepo;
        this.nodeRepo = nodeRepo;
    }

    @Override
    public Mono<DialogNode> getNodeById(String nodeId) {
        return nodeRepo.findById(nodeId)
                .switchIfEmpty(Mono.error(new NoSuchDialogNodeException(nodeId)));
    }

    /**
     * 保存对话信息
     */
    @Override
    public Mono<Dialog> createDialog(Dialog dialog) {
        if(dialog == null){
            throw new NullPointerException("dialog");
        }

        // TODO: 校验RootNodeId 是否存在
        return dialogRepo.findByRid(dialog.getRid())
                .flatMap(existing -> {
                    Optional.ofNullable(dialog.getRootNodeId())
                            .ifPresent(existing::setRootNodeId);
                    return dialogRepo.save(existing);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.debug("Creating new dialog with rid: {}", dialog.getRid());
                    return Mono.just(dialog)
                            .flatMap(dialogRepo::save);
                }));

    }

    @Override
    public Mono<Dialog> saveDialogDeep(Dialog dialog) {
        return null;
    }

    @Override
    public Mono<DialogNode> createDialogNodeAsRoot(String dialogRid, DialogNode dialogNode) {
        // 1. 持久化 DialogNode
        return nodeRepo.save(dialogNode)
                // 2. 保存Dialog的 RootNodeId
                .flatMap(node-> dialogRepo
                        .updateRootNodeIdByRid(dialogRid, node.getId())
                        .then(Mono.just(node)));

    }

    @Override
    public Mono<DialogNode> createDialogNode(String preNode, DialogNode node) {
        node.setId(null); // 确保 id 重新生成
        return nodeRepo.save(node)
                .flatMap(savedNode -> nodeRepo.findById(preNode)
                        .flatMap(preNodeEntity -> {
                            // 获取前一个节点的邻接表，如果为空则创建新的
                            List<String> adjacencyList = preNodeEntity.getAdjacentNodeIds();
                            if (adjacencyList == null) {
                                adjacencyList = new ArrayList<>();
                            }
                            // 防止重复添加
                            if(adjacencyList.contains(savedNode.getId())){
                                return Mono.just(savedNode);
                            }
                            adjacencyList.add(savedNode.getId());
                            preNodeEntity.setAdjacentNodeIds(adjacencyList);
                            
                            // 保存更新后的前一个节点
                            return nodeRepo.save(preNodeEntity)
                                    .then(Mono.just(savedNode));
                        }));
    }

    @Override
    public Mono<DialogNode> createDialogNodeBetween(String preId, String sucId, DialogNode node) {
        return null;
    }

    @Override
    public Mono<DialogNode> findDialogNodeDeep(String nodeId) {
        return null;
    }

    @Override
    public Mono<DialogNode> addNodeOption(String nodeId, DialogOption option) {
        return getNodeById(nodeId)
                .flatMap(node->{
                    node.getOptions().add(option);
                    return nodeRepo.save(node);
                });
    }

    @Override
    public Mono<DialogNode> addNodeOptionGuard(String nodeId, String optionId) {
        return getNodeById(nodeId)
                .flatMap(node->{
                    node.getOptionGuards().add(new OptionGuard(optionId));
                    return nodeRepo.save(node);
                });
    }

    @Override
    public Mono<Void> removeDialogNode(String nodeId) {
        return null;
    }

    @Override
    public Mono<Void> deleteDialogNodeDeep(String nodeId) {
        return null;
    }

    @Override
    public Mono<Void> disconnectNode(String prevId, String nextId) {
        return null;
    }

}
