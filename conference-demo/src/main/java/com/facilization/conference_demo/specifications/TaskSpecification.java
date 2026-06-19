package com.facilization.conference_demo.specifications;

import com.facilization.conference_demo.model.Task;
import org.springframework.data.jpa.domain.Specification;

public class TaskSpecification {

    public static Specification<Task> search(String query) {
        return (root, q, cb) -> {  // root → represents the Task table (lets you access fields like title, description)
                                   //cb → CriteriaBuilder (used to build conditions like SQL WHERE clauses)
            if (query == null || query.isEmpty())
                return cb.conjunction(); // means TRUE condition

            String likePattern = "%" + query.toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("title")), likePattern),
                    cb.like(cb.lower(root.get("description")), likePattern)
            );
        };
    }

    public static Specification<Task> hasStatus(String status) {
        return (root, q, cb) -> {
            if (status == null) return cb.conjunction();
            return cb.equal(root.get("status"), status);
        };
    }
    // filter by priority
    public static Specification<Task> hasPriority(String priority) { // returns prdicate
        return (root, q, cb) -> {
            if (priority == null) return cb.conjunction();
            return cb.equal(root.get("priority"), priority);
        };
    }
    public static Specification<Task> hasUser(String userName) {
        return (root, q, cb) -> {
            if (userName == null) return cb.conjunction();
            return cb.equal(root.get("assignee").get("email"), userName);
        };
    }

}

