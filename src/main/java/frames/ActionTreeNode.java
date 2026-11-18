package frames;

import javax.swing.tree.DefaultMutableTreeNode;

public class ActionTreeNode extends DefaultMutableTreeNode {
    private final Runnable onSelectAction;

    public ActionTreeNode(Object userObject, Runnable onSelectAction) {
        super(userObject);
        this.onSelectAction = onSelectAction;
    }

    public void select() {
        if (onSelectAction != null) {
            onSelectAction.run();
        }
    }
}