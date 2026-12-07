class Teacher {
    String teacherId;
    String name;
    String department;
    boolean active;
}

class CourseOffering {
    String courseCode;
    String semester;
    String teacherId;
    String status;     // ACTIVE or SUSPENDED
}

enum ResignationResult {
    SUCCESS,
    TEACHER_NOT_FOUND,
    PROFILE_HAS_ACTIVE_COURSES
}

enum ReplacementResult {
    SUCCESS,
    NO_REPLACEMENT_FOUND,
    COURSE_NOT_SUSPENDED
}

interface UniversityAuthService {
    void dropAuthentication(String teacherId);
    void grantAuthentication(String teacherId, String role);
    boolean isAuthenticated(String teacherId);
}

interface TeacherAndCourseRecords {
    Teacher findTeacher(String teacherId);
    CourseOffering findOffering(String courseCode);
    Teacher[] findAvailableTeachers(String searchSpec);

    // Atomically suspends every active course of the teacher, deletes the profile,
    // uploads the change to the database, and returns the outcome.
    ResignationResult suspendCoursesAndDeleteProfile(String teacherId);

    // Atomically reassigns a suspended course to the new teacher
    // and uploads the updated course info to the database.
    ReplacementResult uploadCourseInfoAndAssignTeacher(String courseCode, String newTeacherId);
}

class ReplacementEligibilityChecker {

    boolean isEligibleReplacement(Teacher candidate) {
        if (candidate == null) {
            return false;
        }

        if (!candidate.active) {
            return false;
        }

        return true;
    }
}

class TeacherResignationService {
    private TeacherAndCourseRecords records;
    private UniversityAuthService authService;
    private ReplacementEligibilityChecker replacementChecker;

    ResignationResult resign(String teacherId) {
        Teacher teacher = records.findTeacher(teacherId);

        if (teacher == null) {
            return ResignationResult.TEACHER_NOT_FOUND;
        }

        authService.dropAuthentication(teacherId);

        return records.suspendCoursesAndDeleteProfile(teacherId);
    }

    ReplacementResult replaceTeacher(String courseCode, String searchSpec) {
        CourseOffering offering = records.findOffering(courseCode);

        if (offering == null) {
            return ReplacementResult.NO_REPLACEMENT_FOUND;
        }

        if (!"SUSPENDED".equals(offering.status)) {
            return ReplacementResult.COURSE_NOT_SUSPENDED;
        }

        Teacher[] candidates = records.findAvailableTeachers(searchSpec);
        Teacher replacement = null;
        for (Teacher candidate : candidates) {
            if (replacementChecker.isEligibleReplacement(candidate)) {
                replacement = candidate;
                break;
            }
        }

        if (replacement == null) {
            return ReplacementResult.NO_REPLACEMENT_FOUND;
        }

        ReplacementResult result =
                records.uploadCourseInfoAndAssignTeacher(courseCode, replacement.teacherId);

        if (result == ReplacementResult.SUCCESS) {
            authService.grantAuthentication(replacement.teacherId, "TEACHER");
        }

        return result;
    }
}

class StudyAdminPortal {
    private TeacherAndCourseRecords records;
    private TeacherResignationService resignationService;

    void processResignation(String teacherId) {
        ResignationResult result = resignationService.resign(teacherId);

        if (result == ResignationResult.TEACHER_NOT_FOUND) {
            showTeacherNotFoundMessage();
        } else if (result == ResignationResult.PROFILE_HAS_ACTIVE_COURSES) {
            showActiveCoursesMessage();
        } else if (result == ResignationResult.SUCCESS) {
            showResignationConfirmation();
        }
    }

    void processReplacement(String courseCode, String searchSpec) {
        ReplacementResult result =
                resignationService.replaceTeacher(courseCode, searchSpec);

        if (result == ReplacementResult.NO_REPLACEMENT_FOUND) {
            showNoReplacementMessage();
        } else if (result == ReplacementResult.COURSE_NOT_SUSPENDED) {
            showCourseNotSuspendedMessage();
        } else if (result == ReplacementResult.SUCCESS) {
            showReplacementConfirmation();
        }
    }

    // Success and failure messages
    private void showTeacherNotFoundMessage() {}
    private void showActiveCoursesMessage() {}
    private void showResignationConfirmation() {}
    private void showNoReplacementMessage() {}
    private void showCourseNotSuspendedMessage() {}
    private void showReplacementConfirmation() {}
}