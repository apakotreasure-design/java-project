public class GradeCalculator {
    // Convert numeric marks into grades
    public static String getGrade(int marks) {
        if (marks >= 90) return "A+";
        else if (marks >= 85) return "A";
        else if (marks >= 80) return "B+";
        else if (marks >= 75) return "B";
        else if (marks >= 70) return "C+";
        else if (marks >= 65) return "C";
        else if (marks >= 60) return "D";
        else if (marks >= 50) return "E";
        else return "F";
    }
}
