package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.Dialog;
import icu.lyt0628.qs.model.dialog.DialogNode;
import icu.lyt0628.qs.model.dialog.DialogOption;
import reactor.core.publisher.Mono;

/**
 * 对话节点不需要独立的操作，随时保证没有无头节点出现
 *
 * 先来设计 故事点 和 场景 吧
 */
public interface DialogService {
    Mono<DialogNode> getNodeById(String nodeId);
    /**
     * 创建一个新节点，或是保存节点的元信息. rid 唯一标识一个 资源
     */
    Mono<Dialog> createDialog(Dialog dialog);

    /**
     * 递归的保存对话，包括所有级联的对话节点
     * 如果对话或节点不存在，则创建
     */
    Mono<Dialog> saveDialogDeep(Dialog dialog);

    /**
     * 创建一个新对话节点，并将它作为对话的根节点
     * 如果对话不存在，或者对话的根节点已经存在报错
     */
    Mono<DialogNode> createDialogNodeAsRoot(String dialogRid,
                                            DialogNode dialogNode);

    /**
     * 创建一个对话节点，并指定它的前驱节点
     */
    Mono<DialogNode> createDialogNode(String prevNode,DialogNode node);

    Mono<DialogNode> createDialogNodeBetween(String preId, String sucId, DialogNode node);



    /**
     * 递归的查找对话节点
     */
    Mono<DialogNode> findDialogNodeDeep(String nodeId);

    Mono<DialogNode> addNodeOption(String nodeId, DialogOption option);
    Mono<DialogNode> addNodeOptionGuard(String nodeId, String optionId);

    /**
     * 删除某一对话节点，它的前驱会连到它的后继
     */
    Mono<Void> removeDialogNode(String nodeId);

    /**
     * 递归的删除节点，如果节点是根节点，则清空对应对话的 rootNodeId。
     * 如果是某节点的后缀，则删除前驱节点的引用
     */
    Mono<Void> deleteDialogNodeDeep(String nodeId);

    /**
     * 切断两个节点之间的连接，如果没有额外连接，
     * 后面节点就成为无头节点，
     * 如果后面节点称为了无头节点，就被直接递归删除
     */
    Mono<Void> disconnectNode(String prevId, String nextId);

}
