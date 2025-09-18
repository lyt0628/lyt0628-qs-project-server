package icu.lyt0628.qs.jfbx;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FBXNode {
    private final String name;
    private final FBXNode parent;
    private final List<FBXNode> children;
    private final List<FBXProperty> properties;

    public FBXNode(String name, FBXNode parent) {
        this.name = name;
        this.parent = parent;
        this.children = new ArrayList<>();
        this.properties = new ArrayList<>();
    }

    public void addChild(FBXNode node) {
        children.add(node);
    }

    public void addProperty(FBXProperty property) {
        properties.add(property);
    }

    public FBXNode getParent() {
        return parent;
    }

    public List<FBXNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public List<FBXProperty> getProperties() {
        return Collections.unmodifiableList(properties);
    }

    public FBXNode getChild(int index) {
        return children.get(index);
    }

    // 通过路径获取节点
    public FBXNode getNodeByPath(String path) {
        String[] pathParts = path.split("/");
        return getNodeByPath(pathParts, 0);
    }

    private FBXNode getNodeByPath(String[] pathParts, int level) {
        if (level >= pathParts.length) return this;

        String currentName = pathParts[level];
        for (FBXNode child : children) {
            if (child.getName().equals(currentName)) {
                FBXNode result = child.getNodeByPath(pathParts, level + 1);
                if (result != null) return result;
            }
        }

        return null;
    }

    // 通过名称获取子节点
    public FBXNode getChildByName(String name) {
        for (FBXNode child : children) {
            if (child.getName().equals(name)) {
                return child;
            }
        }
        return null;
    }

    // 通过名称获取所有匹配的子节点
    public List<FBXNode> getChildrenByName(String name) {
        List<FBXNode> result = new ArrayList<>();
        for (FBXNode child : children) {
            if (child.getName().equals(name)) {
                result.add(child);
            }
        }
        return result;
    }

    public int getChildCount() {
        return children.size();
    }

    public int getPropertyCount() {
        return properties.size();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "FBXNode [name=" + name + ", children=" + children.size() +
                ", properties=" + properties.size() + "]";
    }
}