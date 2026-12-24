package com.meetops.assignment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Service
public class AssignmentService {
    private final JdbcTemplate jdbc;
    public AssignmentService(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Transactional
    public AssignmentDtos.AssignmentCreated create(AssignmentDtos.CreateAssignmentRequest r) {
        if (r.startAt() != null && !r.dueAt().isAfter(r.startAt())) throw new IllegalArgumentException("dueAt must be after startAt");
        String priority = r.priority().toUpperCase();
        if (!List.of("LOW", "MEDIUM", "HIGH", "CRITICAL").contains(priority)) throw new IllegalArgumentException("priority must be LOW, MEDIUM, HIGH or CRITICAL");
        UUID id = UUID.randomUUID();
        jdbc.update("""
            INSERT INTO work_assignments
            (id, organization_id, source_meeting_id, assigned_by_member_id, title, description, priority, status, start_at, due_at, expected_output)
            VALUES (?, ?, ?, ?, ?, ?, ?, 'ASSIGNED', ?, ?, ?)
            """, id, r.organizationId(), r.sourceMeetingId(), r.assignedByMemberId(), r.title(), r.description(), priority,
            timestamp(r.startAt()), Timestamp.from(r.dueAt()), r.expectedOutput());
        for (UUID employeeId : r.employeeMemberIds().stream().distinct().toList()) {
            UUID recipientId = UUID.randomUUID();
            jdbc.update("INSERT INTO assignment_recipients (id, organization_id, assignment_id, employee_member_id) VALUES (?, ?, ?, ?)", recipientId, r.organizationId(), id, employeeId);
            UUID taskId = UUID.randomUUID();
            jdbc.update("INSERT INTO tasks (id, organization_id, assignment_id, recipient_id, title, description, due_at) VALUES (?, ?, ?, ?, ?, ?, ?)", taskId, r.organizationId(), id, recipientId, r.title(), r.description(), Timestamp.from(r.dueAt()));
            jdbc.update("INSERT INTO outbox_events (aggregate_type, aggregate_id, event_type, payload) VALUES ('WORK_ASSIGNMENT', ?, 'TASK_ASSIGNED', jsonb_build_object('assignmentId', ?, 'taskId', ?, 'employeeMemberId', ?))", id, id.toString(), taskId.toString(), employeeId.toString());
        }
        return new AssignmentDtos.AssignmentCreated(id, "ASSIGNED", r.title(), r.dueAt(), r.employeeMemberIds().stream().distinct().toList().size());
    }
    public List<AssignmentDtos.AssignmentView> list(UUID organizationId) {
        return jdbc.query("""
            SELECT id, organization_id, source_meeting_id, assigned_by_member_id, title, description, priority, status, start_at, due_at, expected_output, created_at
            FROM work_assignments WHERE organization_id = ? ORDER BY created_at DESC LIMIT 200
            """, (rs, row) -> new AssignmentDtos.AssignmentView(
                rs.getObject("id", UUID.class), rs.getObject("organization_id", UUID.class), rs.getObject("source_meeting_id", UUID.class),
                rs.getObject("assigned_by_member_id", UUID.class), rs.getString("title"), rs.getString("description"), rs.getString("priority"),
                rs.getString("status"), instant(rs.getTimestamp("start_at")), instant(rs.getTimestamp("due_at")), rs.getString("expected_output"),
                instant(rs.getTimestamp("created_at"))), organizationId);
    }
    private static Timestamp timestamp(Instant i) { return i == null ? null : Timestamp.from(i); }
    private static Instant instant(Timestamp t) { return t == null ? null : t.toInstant(); }
}