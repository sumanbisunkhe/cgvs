package com.techcrushers.nishpachhya.service;

import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;

import java.util.Map;

public interface MatchmakingService {
    /**
     * Generates stable matches between students and universities using the
     * Gale-Shapley algorithm.
     * 
     * @return A map where key is the Student and value is the matched University.
     */
    Map<Student, University> runMatchmaking();
}
