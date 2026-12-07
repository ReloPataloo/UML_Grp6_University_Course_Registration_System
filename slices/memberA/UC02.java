class Student {
    String studentId;
    String programme;
}

class CourseOffering {
    String courseCode;
    String semester;
}

class CourseDetails {
    int capacity;
    int availableSeats;
    String prerequisites;
    String programmeRules;
}

class EligibilityData {
    boolean prerequisitesMet;
    boolean programmeRulesMet;
}

class Enrolment {
    Student student;
    CourseOffering offering;
    String status;
    boolean seatReserved;
}

enum RegistrationResult {
    SUCCESS,
    ALREADY_ENROLLED,
    REQUIREMENTS_NOT_MET,
    COURSE_FULL,
    REGISTRATION_PERIOD_CLOSED
}

interface UniversityIdentityService {
    boolean verifyIdentity(Student student);
}

interface CourseAndEnrolmentRecords {
    CourseOffering[] findAvailableOfferings(String semester);
    CourseDetails getCourseDetails(CourseOffering offering);
    boolean hasEnrolment(Student student, CourseOffering offering);
    EligibilityData getEligibilityData(Student student, CourseOffering offering);

    // Checks the period and capacity, creates the enrolment, and reserves a seat atomically.
    RegistrationResult createEnrolmentAndReserveSeat(Student student, CourseOffering offering);
}

class EligibilityChecker {
    private CourseAndEnrolmentRecords records;

    boolean meetsPrerequisitesAndProgrammeRules(Student student, CourseOffering offering) {
        EligibilityData data = records.getEligibilityData(student, offering);

        if (!data.prerequisitesMet || !data.programmeRulesMet) {
            return false;
        }

        return true;
    }
}

class CourseRegistrationService {
    private CourseAndEnrolmentRecords records;
    private EligibilityChecker eligibilityChecker;

    RegistrationResult register(Student student, CourseOffering offering) {
        if (records.hasEnrolment(student, offering)) {
            return RegistrationResult.ALREADY_ENROLLED;
        }

        if (!eligibilityChecker.meetsPrerequisitesAndProgrammeRules(student, offering)) {
            return RegistrationResult.REQUIREMENTS_NOT_MET;
        }

        return records.createEnrolmentAndReserveSeat(student, offering);
    }
}

class RegistrationPortal {
    private CourseAndEnrolmentRecords records;
    private CourseRegistrationService registrationService;

    void browseAvailableCourses(String semester) {
        CourseOffering[] offerings = records.findAvailableOfferings(semester);
        showAvailableCourses(offerings);
    }

    void selectCourse(CourseOffering offering) {
        CourseDetails details = records.getCourseDetails(offering);
        showCourseDetails(details);
    }

    void confirmRegistration(Student student, CourseOffering offering) {
        RegistrationResult result = registrationService.register(student, offering);

        if (result == RegistrationResult.ALREADY_ENROLLED) {
            showDuplicateEnrolmentMessage();
        } else if (result == RegistrationResult.REQUIREMENTS_NOT_MET) {
            showUnmetRequirementsMessage();
        } else if (result == RegistrationResult.COURSE_FULL
                || result == RegistrationResult.REGISTRATION_PERIOD_CLOSED) {
            showRegistrationFailure();
        } else if (result == RegistrationResult.SUCCESS) {
            showRegistrationConfirmation();
        }
    }

    private void showAvailableCourses(CourseOffering[] offerings) {}
    private void showCourseDetails(CourseDetails details) {}
    
    
    //Failure and success messages
    private void showDuplicateEnrolmentMessage() {}
    private void showUnmetRequirementsMessage() {}
    private void showRegistrationFailure() {}
    private void showRegistrationConfirmation() {}
}