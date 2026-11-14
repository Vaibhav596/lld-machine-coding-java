
import java.util.*;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

// ---------------- JIRA MANAGEMENT ----------------

public class JiraManagement {

    private Map<String, JiraTicket> tickets = new ConcurrentHashMap<>();

    JiraTicket createTicket(String heading, String desc,
                            User reporter, JiraType type) {

        String id = UUID.randomUUID().toString();
        JiraTicket ticket;

        switch (type) {
            case BUG:
                ticket = new BugTicket(id, heading, desc, reporter);
                break;
            case STORY:
                ticket = new StoryTicket(id, heading, desc, reporter);
                break;
            case TASK:
                ticket = new TaskTicket(id, heading, desc, reporter);
                break;
            default:
                throw new IllegalArgumentException();
        }

        tickets.put(id, ticket);
        return ticket;
    }

    boolean assignTicket(String id, User user) {
        JiraTicket t = tickets.get(id);
        return t != null && t.assignTo(user);
    }

    boolean updateTicket(String id, String heading, String desc) {
        JiraTicket t = tickets.get(id);
        return t != null && t.updateDetails(heading, desc);
    }

    boolean addComment(String id, String comment) {
        JiraTicket t = tickets.get(id);
        return t != null && t.addComment(comment);
    }

    boolean transitionTicketToInProgress(String id) {
        JiraTicket t = tickets.get(id);
        return t != null && t.transitionToInProgress();
    }

    boolean transitionTicketToReadyForQA(String id) {
        JiraTicket t = tickets.get(id);
        return t != null && t.transitionToReadyForQA();
    }

    boolean transitionTicketToDone(String id) {
        JiraTicket t = tickets.get(id);
        return t != null && t.transitionToDone();
    }

    boolean transitionTicketToOpen(String id) {
        JiraTicket t = tickets.get(id);
        return t != null && t.transitionToOpen();
    }
}

// ---------------- BASE TICKET ----------------

abstract class JiraTicket {

    private String id, heading, description;
    private User reporter, assignee;
    private List<String> comments = new ArrayList<>();
    private JiraType type;
    private TicketState state = new OpenState();

    JiraTicket(String id, String heading, String desc,
               User reporter, JiraType type) {
        this.id = id;
        this.heading = heading;
        this.description = desc;
        this.reporter = reporter;
        this.type = type;
    }

    boolean assignTo(User user) {
        if (!state.canAssign()) return false;
        this.assignee = user;
        return true;
    }

    boolean updateDetails(String heading, String desc) {
        if (!state.canEdit()) return false;

        if (heading != null) this.heading = heading;
        if (desc != null) this.description = desc;
        return true;
    }

    boolean addComment(String comment) {
        if (!state.canComment()) return false;
        comments.add(comment);
        return true;
    }

    // Delegate transitions to current state

    boolean transitionToInProgress() {
        return state.transitionToInProgress(this);
    }

    boolean transitionToReadyForQA() {
        return state.transitionToReadyForQA(this);
    }

    boolean transitionToDone() {
        return state.transitionToDone(this);
    }

    boolean transitionToOpen() {
        return state.transitionToOpen(this);
    }

    void changeState(TicketState next) {
        state = next;
    }

    String getState() {
        return state.getName();
    }
}

// ---------------- TICKET TYPES ----------------

class BugTicket extends JiraTicket {
    String severity;

    BugTicket(String id, String h, String d, User u) {
        super(id, h, d, u, JiraType.BUG);
    }
}

class StoryTicket extends JiraTicket {
    Integer storyPoints;
    String acceptanceCriteria;

    StoryTicket(String id, String h, String d, User u) {
        super(id, h, d, u, JiraType.STORY);
    }
}

class TaskTicket extends JiraTicket {
    LocalDate dueDate;
    Integer estimatedHours;

    TaskTicket(String id, String h, String d, User u) {
        super(id, h, d, u, JiraType.TASK);
    }
}

// ---------------- STATE PATTERN ----------------

interface TicketState {

    String getName();

    // Default permissions
    default boolean canEdit() { return false; }
    default boolean canAssign() { return false; }
    default boolean canComment() { return true; }

    // Default: transition not allowed
    default boolean transitionToInProgress(JiraTicket t) {
        return false;
    }

    default boolean transitionToReadyForQA(JiraTicket t) {
        return false;
    }

    default boolean transitionToDone(JiraTicket t) {
        return false;
    }

    default boolean transitionToOpen(JiraTicket t) {
        return false;
    }
}

// OPEN

class OpenState implements TicketState {

    public String getName() { return "OPEN"; }

    public boolean canEdit() { return true; }
    public boolean canAssign() { return true; }

    public boolean transitionToInProgress(JiraTicket t) {
        t.changeState(new InProgressState());
        return true;
    }
}

// IN PROGRESS

class InProgressState implements TicketState {

    public String getName() { return "IN_PROGRESS"; }

    public boolean canEdit() { return true; }

    public boolean transitionToReadyForQA(JiraTicket t) {
        t.changeState(new ReadyForQAState());
        return true;
    }
}

// READY FOR QA

class ReadyForQAState implements TicketState {

    public String getName() { return "READY_FOR_QA"; }

    public boolean transitionToDone(JiraTicket t) {
        t.changeState(new DoneState());
        return true;
    }

    public boolean transitionToInProgress(JiraTicket t) {
        t.changeState(new InProgressState());
        return true;
    }
}

// DONE

class DoneState implements TicketState {

    public String getName() { return "DONE"; }

    public boolean canComment() { return false; }

    public boolean transitionToOpen(JiraTicket t) {
        t.changeState(new OpenState());
        return true;
    }
}

// ---------------- OTHER ----------------

class User {
    int id;
    String userName;
}

enum JiraType {
    BUG, STORY, TASK
}
