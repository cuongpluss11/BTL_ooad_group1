package vn.edu.vnu.uet.nckh.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_records")
public class EvaluationRecord {
    @Id
    @Column(name = "evaluation_id")
    private String id;

    @Column(name = "topic_id")
    private String topicId;

    @Column(name = "assignment_id")
    private String assignmentId;

    @Column(name = "evaluator_id")
    private String evaluatorId;

    @Column(name = "evaluation_round")
    private String round;

    private BigDecimal score;
    private String comment;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @Column(name = "is_finalized")
    private boolean finalized;

    @Version
    private Long version;

    protected EvaluationRecord() {}

    public EvaluationRecord(String id, String topic, String assignment, String actor, String round) {
        this.id = id;
        this.topicId = topic;
        this.assignmentId = assignment;
        this.evaluatorId = actor;
        this.round = round;
    }

    public Long version() {
        return version;
    }

    public String id() {
        return id;
    }

    public String topicId() {
        return topicId;
    }

    public String assignmentId() {
        return assignmentId;
    }

    public String evaluatorId() {
        return evaluatorId;
    }

    public String round() {
        return round;
    }

    public BigDecimal score() {
        return score;
    }

    public String comment() {
        return comment;
    }

    public LocalDateTime evaluatedAt() {
        return evaluatedAt;
    }

    public boolean isFinalized() {
        return finalized;
    }

    public void evaluate(BigDecimal score, String comment, LocalDateTime now) {
        this.score = score;
        this.comment = comment;
        this.evaluatedAt = now;
        this.finalized = true;
    }
}
