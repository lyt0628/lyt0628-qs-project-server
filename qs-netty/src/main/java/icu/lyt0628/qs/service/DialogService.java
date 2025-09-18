package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.dialog.Dialog;
import icu.lyt0628.qs.model.dialog.DialogNode;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 对话图的查询服务。我们每次传输的单位够客户端
 * 构造一个对话服务，因此，没必要在分块或者懒加载了。
 * 一个对话故事点不会有太多故事节点的
 *
 * 对话的业务逻辑在客户端，服务端只起一个持久化的作用
 * 因此没必要有domain了，直接传model就好
 *
 * process 的后台 api 用 http 处理，这样更好维护.
 */
public interface DialogService {
    Flux<DialogNode> getDialogNodesRecursively(String rootId);
    /**
     * 获取对话和它的所有对话节点
     */
    Mono<Dialog> getDialogDeep(String dialogId);
}
