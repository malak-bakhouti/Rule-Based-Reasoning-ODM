package boutique;

public class PathGoal {

    private Order order;
    private String start;
    private String destination;
    private String status;
    private PathGoal parentGoal;
    private int depth;
    private String solution = "";

    public PathGoal(Order order, String start, String destination, String status, PathGoal parentGoal, int depth) {
        this.order = order;
        this.start = start;
        this.destination = destination;
        this.status = status;
        this.parentGoal = parentGoal;
        this.depth = depth;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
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

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public void completeWith(PathGoal child) {
        if (child.solution.isEmpty()) {
            this.solution = this.start + ", " + child.start;
        } else {
            this.solution = this.start + ", " + child.solution;
        }
    }
}
