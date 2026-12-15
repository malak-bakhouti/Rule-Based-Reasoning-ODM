package graph;

public class PathGoal {
    private String start;
    private String destination;
    private String status;
    private PathGoal parentGoal;
    private String viaNode;
    private int depth;
    private String path = "";

    public PathGoal() {
    }

    public PathGoal(String start, String destination,
                    String status, PathGoal parentGoal,
                    String viaNode, int depth) {
        this.start = start;
        this.destination = destination;
        this.status = status;
        this.parentGoal = parentGoal;
        this.viaNode = viaNode;
        this.depth = depth;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public PathGoal getParentGoal() {
        return parentGoal;
    }

    public void setParentGoal(PathGoal parentGoal) {
        this.parentGoal = parentGoal;
    }

    public String getViaNode() {
        return viaNode;
    }

    public void setViaNode(String viaNode) {
        this.viaNode = viaNode;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public boolean hasVisited(String node) {
        PathGoal current = this;

        while (current != null) {
            if (java.util.Objects.equals(node, current.getStart())) {
                return true;
            }
            current = current.getParentGoal();
        }

        return false;
    }
}