package graphpath;

public class PathGoal {

    private String start;
    private String destination;
    private String status;
    private PathGoal parentGoal;
    private String viaNode;
    private int depth;
    private String path = "";

    public PathGoal(String start, String destination, String status,
                    PathGoal parentGoal, String viaNode, int depth) {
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

    public String getDestination() {
        return destination;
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

    public PathGoal getRoot() {
        return parentGoal == null ? this : parentGoal.getRoot();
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

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
