package parkinglot.codeStructure.MeetingScheduler;

import java.time.*;
import java.util.*;

class MeetingScheduler {

    ScheduleResult createMeeting(
            User creator, List<User> participants,
            String title, String description,
            ZonedDateTime start, ZonedDateTime end,
            RecurrenceRule rule) {

        Meeting meeting = new Meeting(
                creator, participants, title, description,
                start, end, rule
        );

        // One invitation per participant
        for (User u : meeting.participants) {
            meeting.invitations.put(u, new Invitation(u));
        }

        // Generate one or multiple occurrences
        meeting.occurrences.addAll(generateOccurrences(meeting));

        Map<User, List<MeetingOccurrence>> conflicts = new HashMap<>();

        // Check conflicts and add occurrences regardless
        for (User u : meeting.participants) {
            for (MeetingOccurrence occurrence : meeting.occurrences) {
                List<MeetingOccurrence> found =
                        u.calendar.addAndFindConflicts(occurrence);

                if (!found.isEmpty()) {
                    conflicts.computeIfAbsent(
                            u, k -> new ArrayList<>()
                    ).addAll(found);
                }
            }
        }

        return new ScheduleResult(meeting, conflicts);
    }

    private List<MeetingOccurrence> generateOccurrences(Meeting m) {
        List<MeetingOccurrence> result = new ArrayList<>();

        if (m.recurrenceRule == null) {
            result.add(new MeetingOccurrence(m, m.startTime, m.endTime));
            return result;
        }

        Duration duration = Duration.between(m.startTime, m.endTime);
        ZonedDateTime current = m.startTime;

        while (!current.toLocalDate().isAfter(
                m.recurrenceRule.endDate)) {

            result.add(new MeetingOccurrence(
                    m, current, current.plus(duration)
            ));

            current = m.recurrenceRule.next(current);
        }

        return result;
    }

    void respondToInvitation(Meeting m, User u,
                             InvitationStatus status) {
        synchronized (m) {
            Invitation invitation = m.invitations.get(u);
            invitation.status = status;

            if (status == InvitationStatus.DECLINED) {
                u.calendar.removeAll(m.occurrences);
            }
        }
    }

    Map<User, List<MeetingOccurrence>> rescheduleOccurrence(
            MeetingOccurrence occurrence,
            ZonedDateTime newStart, ZonedDateTime newEnd) {

        Meeting m = occurrence.meeting;
        Map<User, List<MeetingOccurrence>> conflicts = new HashMap<>();

        synchronized (m) {
            for (User u : m.participants) {
                u.calendar.remove(occurrence);
            }

            occurrence.reschedule(newStart, newEnd);

            if (m.recurrenceRule == null) {
                m.startTime = newStart;
                m.endTime = newEnd;
            }

            for (User u : m.participants) {
                Invitation invitation = m.invitations.get(u);

                if (invitation.status == InvitationStatus.DECLINED) {
                    continue;
                }

                List<MeetingOccurrence> found =
                        u.calendar.addAndFindConflicts(occurrence);

                if (!found.isEmpty()) {
                    conflicts.put(u, found);
                }
            }
        }

        return conflicts;
    }

    void cancelMeeting(Meeting m) {
        synchronized (m) {
            m.cancelled = true;

            for (User u : m.participants) {
                u.calendar.removeAll(m.occurrences);
            }

            for (Invitation i : m.invitations.values()) {
                i.status = InvitationStatus.CANCELLED;
            }
        }
    }
}

class Meeting {
    User creator;
    List<User> participants;
    String title, description;
    ZonedDateTime startTime, endTime;
    RecurrenceRule recurrenceRule;

    Map<User, Invitation> invitations = new HashMap<>();
    List<MeetingOccurrence> occurrences = new ArrayList<>();
    boolean cancelled;

    Meeting(User creator, List<User> participants,
            String title, String description,
            ZonedDateTime start, ZonedDateTime end,
            RecurrenceRule rule) {

        this.creator = creator;
        Set<User> attendees = new LinkedHashSet<>(participants);
        attendees.add(creator);
        this.participants = new ArrayList<>(attendees);

        this.title = title;
        this.description = description;
        this.startTime = start;
        this.endTime = end;
        this.recurrenceRule = rule;
    }
}

class MeetingOccurrence {
    Meeting meeting;
    ZonedDateTime startTime, endTime;

    MeetingOccurrence(Meeting meeting,
                      ZonedDateTime start, ZonedDateTime end) {
        this.meeting = meeting;
        this.startTime = start;
        this.endTime = end;
    }

    void reschedule(ZonedDateTime start, ZonedDateTime end) {
        this.startTime = start;
        this.endTime = end;
    }
}

class User {
    int id;
    String name;
    String email;
    UserCalendar calendar = new UserCalendar();
}

class Invitation {
    User recipient;
    InvitationStatus status = InvitationStatus.PENDING;

    Invitation(User recipient) {
        this.recipient = recipient;
    }
}

enum InvitationStatus {
    PENDING, ACCEPTED, DECLINED, CANCELLED
}

enum Frequency {
    DAILY, WEEKLY, MONTHLY
}

class RecurrenceRule {
    Frequency frequency;
    int interval;
    LocalDate endDate;

    ZonedDateTime next(ZonedDateTime current) {
        return switch (frequency) {
            case DAILY -> current.plusDays(interval);
            case WEEKLY -> current.plusWeeks(interval);
            case MONTHLY -> current.plusMonths(interval);
        };
    }
}

class UserCalendar {
    List<MeetingOccurrence> occurrences = new ArrayList<>();

    // Conflict detection + insertion are atomic for this calendar
    synchronized List<MeetingOccurrence> addAndFindConflicts(
            MeetingOccurrence candidate) {

        List<MeetingOccurrence> conflicts = new ArrayList<>();

        for (MeetingOccurrence existing : occurrences) {
            if (candidate.startTime.isBefore(existing.endTime)
                    && existing.startTime.isBefore(candidate.endTime)) {
                conflicts.add(existing);
            }
        }

        // Always add, even when conflicts exist
        occurrences.add(candidate);

        return conflicts;
    }

    synchronized void remove(MeetingOccurrence occurrence) {
        occurrences.remove(occurrence);
    }

    synchronized void removeAll(List<MeetingOccurrence> meetings) {
        occurrences.removeAll(meetings);
    }
}

class ScheduleResult {
    Meeting meeting;
    Map<User, List<MeetingOccurrence>> conflicts;

    ScheduleResult(Meeting meeting,
                   Map<User, List<MeetingOccurrence>> conflicts) {
        this.meeting = meeting;
        this.conflicts = conflicts;
    }
}