package com.app.pojos;

import jakarta.persistence.*;

@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id")
    private Integer questionId;

    @Column(name = "question_message", length = 500)
    private String questionMessage;

    @Column(length = 1000)
    private String answer;

    @Column(length = 50)
    private String category;

    @Column
    private Boolean active = true;

    public Question() {
    }

    public Question(Integer questionId, String questionMessage, String answer, String category, Boolean active) {
        this.questionId = questionId;
        this.questionMessage = questionMessage;
        this.answer = answer;
        this.category = category;
        this.active = active;
    }

    public Integer getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Integer questionId) {
        this.questionId = questionId;
    }

    public String getQuestionMessage() {
        return questionMessage;
    }

    public void setQuestionMessage(String questionMessage) {
        this.questionMessage = questionMessage;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
