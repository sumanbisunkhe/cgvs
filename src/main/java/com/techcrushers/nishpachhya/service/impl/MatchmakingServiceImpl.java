package com.techcrushers.nishpachhya.service.impl;

import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;
import com.techcrushers.nishpachhya.repository.StudentRepository;
import com.techcrushers.nishpachhya.repository.UniversityRepository;
import com.techcrushers.nishpachhya.service.MatchmakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MatchmakingServiceImpl implements MatchmakingService {

    private final StudentRepository studentRepository;
    private final UniversityRepository universityRepository;

    @Override
    public Map<Student, University> runMatchmaking() {
        // 1. Fetch only participants who are both email-verified AND active
        List<Student> students = studentRepository.findByIsEmailVerifiedTrueAndIsActiveTrue();
        List<University> universities = universityRepository.findByIsEmailVerifiedTrueAndIsActiveTrue();

        // 2. Prepare Data Structures
        // Preference Lists for Students: Map<StudentId, Queue<University>>
        Map<Integer, Queue<University>> studentPreferences = new HashMap<>();

        // Helper map to look up student by ID
        Map<Integer, Student> studentMap = new HashMap<>();
        for (Student s : students) {
            studentMap.put(s.getId(), s);
        }

        // 3. Build Preference Lists for Students
        // A student only ranks universities they are eligible for.
        for (Student student : students) {
            List<University> eligibleUnis = new ArrayList<>();
            for (University uni : universities) {
                if (isEligible(student, uni)) {
                    eligibleUnis.add(uni);
                }
            }

            // Sort eligible universities based on Student's criteria
            // Strategy: 1. Higher Min GPA (Prestige) desc, 2. Lower Tuition cost asc
            eligibleUnis.sort((u1, u2) -> {
                // Determine 'prestige' or sorting criteria
                // Using MinGpaRequired as a proxy for prestige (Higher is better/harder)
                double u1Gpa = u1.getMinGpaRequired() != null ? u1.getMinGpaRequired() : 0.0;
                double u2Gpa = u2.getMinGpaRequired() != null ? u2.getMinGpaRequired() : 0.0;

                int gpaCompare = Double.compare(u2Gpa, u1Gpa);
                if (gpaCompare != 0)
                    return gpaCompare;

                // If equal prestige, prefer cheaper
                double u1Fee = u1.getAverageTuitionFee() != null ? u1.getAverageTuitionFee() : 0.0;
                double u2Fee = u2.getAverageTuitionFee() != null ? u2.getAverageTuitionFee() : 0.0;

                return Double.compare(u1Fee, u2Fee);
            });

            studentPreferences.put(student.getId(), new LinkedList<>(eligibleUnis));
        }

        // 4. Gale-Shapley Algorithm Execution
        // Matches: University -> Student (Since we assume 1-to-1 mapping for simplicity
        // given no capacity field)
        // Note: Realistically universities have multiple slots.
        // If we strictly implement "Stable Marriage" it is 1-to-1.

        Map<Integer, Integer> uniEngagements = new HashMap<>(); // UniID -> StudentID
        Queue<Integer> freeStudents = new LinkedList<>();

        // Initialize free students (only those who have at least one eligible,
        // preferred university)
        for (Student s : students) {
            if (!studentPreferences.get(s.getId()).isEmpty()) {
                freeStudents.add(s.getId());
            }
        }

        while (!freeStudents.isEmpty()) {
            Integer studentId = freeStudents.poll();
            Student student = studentMap.get(studentId);
            Queue<University> prefs = studentPreferences.get(studentId);

            if (prefs != null && !prefs.isEmpty()) {
                University proposedUni = prefs.poll(); // Get top choice
                Integer proposedUniId = proposedUni.getId();

                if (!uniEngagements.containsKey(proposedUniId)) {
                    // University is free, engage
                    uniEngagements.put(proposedUniId, studentId);
                } else {
                    // University is currently engaged
                    Integer currentPartnerId = uniEngagements.get(proposedUniId);
                    Student currentPartner = studentMap.get(currentPartnerId);

                    // Check if University prefers new student over current partner
                    if (universityPrefersNewStudent(proposedUni, currentPartner, student)) {
                        // University breaks simple engagement with currentPartner
                        uniEngagements.put(proposedUniId, studentId);
                        // Current partner becomes free
                        freeStudents.add(currentPartnerId);
                    } else {
                        // University rejects proposal, student remains free (will try next preference
                        // in next iteration)
                        freeStudents.add(studentId);
                    }
                }
            }
            // If prefs is empty, student remains unmatched (and removed from freeStudents
            // queue effectively)
        }

        // 5. Transform result to Map<Student, University>
        Map<Student, University> finalMatches = new HashMap<>();
        Map<Integer, University> universityMap = new HashMap<>();
        for (University u : universities)
            universityMap.put(u.getId(), u);

        for (Map.Entry<Integer, Integer> entry : uniEngagements.entrySet()) {
            University u = universityMap.get(entry.getKey());
            Student s = studentMap.get(entry.getValue());
            finalMatches.put(s, u);
        }

        return finalMatches;
    }

    /**
     * Checks if a student meets the university's hard requirements.
     */
    private boolean isEligible(Student student, University university) {
        // Safe null handling: treat nulls as 0.0
        double sGpa = student.getGpa() != null ? student.getGpa() : 0.0;
        double uMinGpa = university.getMinGpaRequired() != null ? university.getMinGpaRequired() : 0.0;

        if (sGpa < uMinGpa) {
            return false;
        }

        double sBudget = student.getAnnualBudget() != null ? student.getAnnualBudget() : 0.0;
        double uTuition = university.getAverageTuitionFee() != null ? university.getAverageTuitionFee() : 0.0;

        if (sBudget < uTuition) {
            return false;
        }

        return true;
    }

    /**
     * Determines if the University prefers the new student over the current one.
     * Strategy: 1. Higher GPA, 2. Higher IELTS (if available), 3. Higher Budget
     * (Revenue)
     */
    private boolean universityPrefersNewStudent(University uni, Student current, Student candidate) {
        // Compare GPA (Higher is better)
        double gpa1 = current.getGpa() != null ? current.getGpa() : 0.0;
        double gpa2 = candidate.getGpa() != null ? candidate.getGpa() : 0.0;

        if (Double.compare(gpa2, gpa1) > 0)
            return true; // Candidate has higher GPA
        if (Double.compare(gpa2, gpa1) < 0)
            return false;

        // If GPA is equal, check IELTS
        int ielts1 = current.getIeltsScore() != null ? current.getIeltsScore() : 0;
        int ielts2 = candidate.getIeltsScore() != null ? candidate.getIeltsScore() : 0;

        if (ielts2 > ielts1)
            return true;
        if (ielts2 < ielts1)
            return false;

        // If both equal, stick with current (stable)
        return false;
    }
}
