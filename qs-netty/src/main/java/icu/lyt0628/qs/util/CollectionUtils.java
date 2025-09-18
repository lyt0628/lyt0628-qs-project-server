package icu.lyt0628.qs.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

public class CollectionUtils {
    /**
     * 迭代，允许过程中对集合修改
     */
     public static <T> void safeIterate(Collection<T> iter, Consumer<T> cb){
        List<T> completedBehaviours = new ArrayList<>();
        List<T> todoBehaviours = new LinkedList<>(iter);

        do{
            for (T b : todoBehaviours) {
                cb.accept(b);
                completedBehaviours.add(b);
            }
            todoBehaviours = iter.stream()
                    .filter(b->!completedBehaviours.contains(b)).toList();

        } while (!todoBehaviours.isEmpty());
    }
}
