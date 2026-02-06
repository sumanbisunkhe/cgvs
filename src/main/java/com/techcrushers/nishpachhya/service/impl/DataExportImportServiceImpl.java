package com.techcrushers.nishpachhya.service.impl;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;
import com.techcrushers.nishpachhya.enums.FieldOfStudy;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.repository.ConsultancyRepository;
import com.techcrushers.nishpachhya.repository.StudentRepository;
import com.techcrushers.nishpachhya.repository.UniversityRepository;
import com.techcrushers.nishpachhya.service.DataExportImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataExportImportServiceImpl implements DataExportImportService {

    private final StudentRepository studentRepository;
    private final UniversityRepository universityRepository;
    private final ConsultancyRepository consultancyRepository;
    private final PasswordEncoder passwordEncoder;

    // --- Students ---

    @Override
    public void exportStudents(Writer writer) {
        List<Student> students = studentRepository.findAll();
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            // Header
            csvWriter.writeNext(new String[] {
                    "Id", "FirstName", "MiddleName", "LastName", "Email", "Role", "ProfilePictureUrl",
                    "IsEmailVerified", "IsActive", "CreatedAt", "UpdatedAt", "GPA", "IELTS", "Budget",
                    "FieldOfInterest", "IsVisaApproved"
            });

            for (Student s : students) {
                csvWriter.writeNext(new String[] {
                        String.valueOf(s.getId()),
                        s.getFirstName(),
                        s.getMiddleName(),
                        s.getLastName(),
                        s.getEmail(),
                        s.getRole() != null ? s.getRole().name() : "",
                        s.getProfilePictureUrl(),
                        String.valueOf(s.isEmailVerified()),
                        String.valueOf(s.isActive()),
                        String.valueOf(s.getCreatedAt()),
                        String.valueOf(s.getUpdatedAt()),
                        s.getGpa() != null ? String.valueOf(s.getGpa()) : "",
                        s.getIeltsScore() != null ? String.valueOf(s.getIeltsScore()) : "",
                        s.getAnnualBudget() != null ? String.valueOf(s.getAnnualBudget()) : "",
                        s.getFieldOfInterest() != null ? s.getFieldOfInterest().name() : "",
                        String.valueOf(s.isVisaApproved())
                });
            }
        } catch (IOException e) {
            log.error("Error exporting students", e);
            throw new RuntimeException("Failed to export students", e);
        }
    }

    @Override
    @Transactional
    public void importStudents(InputStream inputStream) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream))) {
            String[] data;
            boolean firstLine = true;
            while ((data = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                if (data.length < 5)
                    continue;

                // Format: 0:Id, 1:FirstName, 2:MiddleName, 3:LastName, 4:Email, 5:Role,
                // 6:ProfilePictureUrl, 7:IsEmailVerified, 8:IsActive, 9:CreatedAt,
                // 10:UpdatedAt, 11:GPA, 12:IELTS, 13:Budget, 14:FieldOfInterest,
                // 15:IsVisaApproved

                String email = data[4];
                Student student = new Student();

                student.setFirstName(data[1]);
                student.setMiddleName(getOrNull(data, 2));
                student.setLastName(data[3]);
                student.setEmail(email);
                student.setPassword(passwordEncoder.encode("default123"));
                student.setRole(Role.STUDENT);
                student.setProfilePictureUrl(getOrNull(data, 6));
                student.setEmailVerified(Boolean.parseBoolean(getOrNull(data, 7)));
                student.setActive(Boolean.parseBoolean(getOrNull(data, 8)));

                if (data.length > 11 && !data[11].isEmpty())
                    student.setGpa(Double.parseDouble(data[11]));
                if (data.length > 12 && !data[12].isEmpty())
                    student.setIeltsScore(Integer.parseInt(data[12]));
                if (data.length > 13 && !data[13].isEmpty())
                    student.setAnnualBudget(Double.parseDouble(data[13]));
                if (data.length > 14 && !data[14].isEmpty())
                    student.setFieldOfInterest(FieldOfStudy.valueOf(data[14]));
                if (data.length > 15 && !data[15].isEmpty())
                    student.setVisaApproved(Boolean.parseBoolean(data[15]));

                studentRepository.save(student);
            }
        } catch (IOException | CsvValidationException e) {
            log.error("Error importing students", e);
            throw new RuntimeException("Failed to import students", e);
        }
    }

    // --- Universities ---

    @Override
    public void exportUniversities(Writer writer) {
        List<University> universities = universityRepository.findAll();
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            csvWriter.writeNext(new String[] {
                    "Id", "FirstName", "MiddleName", "LastName", "Email", "Role", "ProfilePictureUrl",
                    "IsEmailVerified", "IsActive", "CreatedAt", "UpdatedAt", "Country", "MinGPA", "AvgTuition",
                    "Website"
            });

            for (University u : universities) {
                csvWriter.writeNext(new String[] {
                        String.valueOf(u.getId()),
                        u.getFirstName(),
                        u.getMiddleName(),
                        u.getLastName(),
                        u.getEmail(),
                        u.getRole() != null ? u.getRole().name() : "",
                        u.getProfilePictureUrl(),
                        String.valueOf(u.isEmailVerified()),
                        String.valueOf(u.isActive()),
                        String.valueOf(u.getCreatedAt()),
                        String.valueOf(u.getUpdatedAt()),
                        u.getCountry(),
                        u.getMinGpaRequired() != null ? String.valueOf(u.getMinGpaRequired()) : "",
                        u.getAverageTuitionFee() != null ? String.valueOf(u.getAverageTuitionFee()) : "",
                        u.getWebsiteUrl()
                });
            }
        } catch (IOException e) {
            log.error("Error exporting universities", e);
            throw new RuntimeException("Failed to export universities", e);
        }
    }

    @Override
    @Transactional
    public void importUniversities(InputStream inputStream) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream))) {
            String[] data;
            boolean firstLine = true;
            while ((data = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                if (data.length < 5)
                    continue;

                University uni = new University();
                uni.setFirstName(data[1]);
                uni.setMiddleName(getOrNull(data, 2));
                uni.setLastName(data[3]);
                uni.setEmail(data[4]);
                uni.setPassword(passwordEncoder.encode("default123"));
                uni.setRole(Role.UNIVERSITY);
                uni.setProfilePictureUrl(getOrNull(data, 6));
                uni.setEmailVerified(Boolean.parseBoolean(getOrNull(data, 7)));
                uni.setActive(Boolean.parseBoolean(getOrNull(data, 8)));

                if (data.length > 11)
                    uni.setCountry(data[11]);
                if (data.length > 12 && !data[12].isEmpty())
                    uni.setMinGpaRequired(Double.parseDouble(data[12]));
                if (data.length > 13 && !data[13].isEmpty())
                    uni.setAverageTuitionFee(Double.parseDouble(data[13]));
                if (data.length > 14)
                    uni.setWebsiteUrl(data[14]);

                universityRepository.save(uni);
            }
        } catch (IOException | CsvValidationException e) {
            log.error("Error importing universities", e);
            throw new RuntimeException("Failed to import universities", e);
        }
    }

    // --- Consultancies ---

    @Override
    public void exportConsultancies(Writer writer) {
        List<Consultancy> consultancies = consultancyRepository.findAll();
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            csvWriter.writeNext(new String[] {
                    "Id", "FirstName", "MiddleName", "LastName", "Email", "Role", "ProfilePictureUrl",
                    "IsEmailVerified", "IsActive", "CreatedAt", "UpdatedAt", "PanNumber", "IsMoeCertified", "Address",
                    "ContactNumber", "Rating"
            });

            for (Consultancy c : consultancies) {
                csvWriter.writeNext(new String[] {
                        String.valueOf(c.getId()),
                        c.getFirstName(),
                        c.getMiddleName(),
                        c.getLastName(),
                        c.getEmail(),
                        c.getRole() != null ? c.getRole().name() : "",
                        c.getProfilePictureUrl(),
                        String.valueOf(c.isEmailVerified()),
                        String.valueOf(c.isActive()),
                        String.valueOf(c.getCreatedAt()),
                        String.valueOf(c.getUpdatedAt()),
                        c.getPanNumber(),
                        String.valueOf(c.isMoeCertified()),
                        c.getAddress(),
                        c.getContactNumber(),
                        c.getRating() != null ? String.valueOf(c.getRating()) : ""
                });
            }
        } catch (IOException e) {
            log.error("Error exporting consultancies", e);
            throw new RuntimeException("Failed to export consultancies", e);
        }
    }

    @Override
    @Transactional
    public void importConsultancies(InputStream inputStream) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream))) {
            String[] data;
            boolean firstLine = true;
            while ((data = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                if (data.length < 5)
                    continue;

                Consultancy cons = new Consultancy();
                cons.setFirstName(data[1]);
                cons.setMiddleName(getOrNull(data, 2));
                cons.setLastName(data[3]);
                cons.setEmail(data[4]);
                cons.setPassword(passwordEncoder.encode("default123"));
                cons.setRole(Role.CONSULTANCY);
                cons.setProfilePictureUrl(getOrNull(data, 6));
                cons.setEmailVerified(Boolean.parseBoolean(getOrNull(data, 7)));
                cons.setActive(Boolean.parseBoolean(getOrNull(data, 8)));

                if (data.length > 11)
                    cons.setPanNumber(data[11]);
                if (data.length > 12 && !data[12].isEmpty())
                    cons.setMoeCertified(Boolean.parseBoolean(data[12]));
                if (data.length > 13)
                    cons.setAddress(data[13]);
                if (data.length > 14)
                    cons.setContactNumber(data[14]);
                if (data.length > 15 && !data[15].isEmpty())
                    cons.setRating(Double.parseDouble(data[15]));

                consultancyRepository.save(cons);
            }
        } catch (IOException | CsvValidationException e) {
            log.error("Error importing consultancies", e);
            throw new RuntimeException("Failed to import consultancies", e);
        }
    }

    // --- Helpers ---

    private String getOrNull(String[] data, int index) {
        if (index >= data.length)
            return null;
        String val = data[index];
        return (val == null || val.trim().isEmpty()) ? null : val;
    }
}
