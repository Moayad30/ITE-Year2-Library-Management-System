




public class Validator {


    public static final int ISBN_MIN_LEN    = 3;
    public static final int ISBN_MAX_LEN    = 20;
    public static final int TITLE_MAX_LEN   = 150;
    public static final int AUTHOR_MAX_LEN  = 100;
    public static final int NAME_MAX_LEN    = 80;
    public static final int ID_MIN_LEN      = 2;
    public static final int ID_MAX_LEN      = 20;
    public static final int MAX_COPIES      = 500;
    public static final int MAX_BORROW_DAYS = 180;
    public static final int MIN_BORROW_DAYS = 1;


    public static String validateIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return "رقم ISBN لا يمكن أن يكون فارغاً.";
        }
        String trimmed = isbn.trim();
        if (trimmed.length() < ISBN_MIN_LEN) {
            return "رقم ISBN قصير جداً (الحد الأدنى " + ISBN_MIN_LEN + " أحرف).";
        }
        if (trimmed.length() > ISBN_MAX_LEN) {
            return "رقم ISBN طويل جداً (الحد الأقصى " + ISBN_MAX_LEN + " حرفاً).";
        }
        if (!trimmed.matches("[0-9\\-]+")) {
            return "رقم ISBN يجب أن يحتوي أرقاماً وشرطات (-) فقط، ولا يقبل حروفاً أو رموزاً.";
        }
        if (trimmed.startsWith("-") || trimmed.endsWith("-")) {
            return "رقم ISBN لا يجب أن يبدأ أو ينتهي بشرطة.";
        }
        if (trimmed.contains("--")) {
            return "رقم ISBN لا يجب أن يحتوي شرطتين متتاليتين.";
        }
        if (!trimmed.matches(".*[0-9].*")) {
            return "رقم ISBN يجب أن يحتوي على أرقام.";
        }
        return null;
    }


    public static String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "عنوان الكتاب لا يمكن أن يكون فارغاً.";
        }
        if (title.trim().length() > TITLE_MAX_LEN) {
            return "عنوان الكتاب طويل جداً (الحد الأقصى " + TITLE_MAX_LEN + " حرفاً).";
        }
        if (title.contains(";")) {
            return "عنوان الكتاب لا يجب أن يحتوي على الرمز (;).";
        }
        return null;
    }

    public static String validateAuthorName(String authorName) {
        if (authorName == null || authorName.trim().isEmpty()) {
            return "اسم المؤلف لا يمكن أن يكون فارغاً.";
        }
        if (authorName.trim().length() > AUTHOR_MAX_LEN) {
            return "اسم المؤلف طويل جداً (الحد الأقصى " + AUTHOR_MAX_LEN + " حرفاً).";
        }
        if (authorName.contains(";")) {
            return "اسم المؤلف لا يجب أن يحتوي على الرمز (;).";
        }
        if (!authorName.trim().matches(".*[a-zA-Z\\u0600-\\u06FF].*")) {
            return "اسم المؤلف يجب أن يحتوي على حروف.";
        }
        return null;
    }


    public static String validateCopiesText(String copiesText) {
        if (copiesText == null || copiesText.trim().isEmpty()) {
            return "عدد النسخ لا يمكن أن يكون فارغاً.";
        }
        if (!copiesText.trim().matches("[0-9]+")) {
            return "عدد النسخ يجب أن يكون رقماً صحيحاً موجباً (أرقام فقط، بدون أحرف أو رموز).";
        }
        int copies;
        try {
            copies = Integer.parseInt(copiesText.trim());
        } catch (NumberFormatException e) {
            return "عدد النسخ كبير جداً لا يمكن قراءته.";
        }
        if (copies <= 0) {
            return "عدد النسخ يجب أن يكون أكبر من صفر.";
        }
        if (copies > MAX_COPIES) {
            return "عدد النسخ كبير جداً (الحد الأقصى " + MAX_COPIES + " نسخة).";
        }
        return null;
    }

    public static String validateCopies(int copies) {
        if (copies <= 0) return "عدد النسخ يجب أن يكون أكبر من صفر.";
        if (copies > MAX_COPIES) return "عدد النسخ كبير جداً (الحد الأقصى " + MAX_COPIES + " نسخة).";
        return null;
    }


    public static String validateMemberId(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            return "رقم المستعير لا يمكن أن يكون فارغاً.";
        }
        String trimmed = memberId.trim();
        if (trimmed.length() < ID_MIN_LEN) {
            return "رقم المستعير قصير جداً (الحد الأدنى " + ID_MIN_LEN + " حرفين).";
        }
        if (trimmed.length() > ID_MAX_LEN) {
            return "رقم المستعير طويل جداً (الحد الأقصى " + ID_MAX_LEN + " حرفاً).";
        }
        if (!trimmed.matches("[a-zA-Z0-9\\-_]+")) {
            return "رقم المستعير يجب أن يحتوي أحرفاً إنجليزية وأرقاماً وشرطات فقط (بدون مسافات أو رموز خاصة).";
        }
        if (trimmed.contains(";")) {
            return "رقم المستعير لا يجب أن يحتوي على الرمز (;).";
        }
        return null;
    }


    public static String validateMemberName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "اسم المستعير لا يمكن أن يكون فارغاً.";
        }
        if (name.trim().length() > NAME_MAX_LEN) {
            return "اسم المستعير طويل جداً (الحد الأقصى " + NAME_MAX_LEN + " حرفاً).";
        }
        if (name.contains(";")) {
            return "اسم المستعير لا يجب أن يحتوي على الرمز (;).";
        }

        if (!name.trim().matches(".*[a-zA-Z\\u0600-\\u06FF].*")) {
            return "اسم المستعير يجب أن يحتوي على حروف.";
        }
        return null;
    }

    public static String validateMemberType(String type) {
        if (!Member.STUDENT.equals(type) && !Member.GRADUATE.equals(type)) {
            return "نوع المستعير يجب أن يكون STUDENT أو GRADUATE فقط.";
        }
        return null;
    }

    public static String validateBorrowDaysText(String daysText) {
        if (daysText == null || daysText.trim().isEmpty()) {
            return "مدة الاستعارة لا يمكن أن تكون فارغة.";
        }
        if (!daysText.trim().matches("[0-9]+")) {
            return "مدة الاستعارة يجب أن تكون رقماً صحيحاً موجباً (أرقام فقط).";
        }
        int days;
        try {
            days = Integer.parseInt(daysText.trim());
        } catch (NumberFormatException e) {
            return "مدة الاستعارة كبيرة جداً لا يمكن قراءتها.";
        }
        if (days < MIN_BORROW_DAYS) {
            return "مدة الاستعارة يجب أن تكون يوماً واحداً على الأقل.";
        }
        if (days > MAX_BORROW_DAYS) {
            return "مدة الاستعارة كبيرة جداً (الحد الأقصى " + MAX_BORROW_DAYS + " يوماً).";
        }
        return null;
    }

    public static String validateBorrowDays(int days) {
        if (days < MIN_BORROW_DAYS) return "مدة الاستعارة يجب أن تكون يوماً واحداً على الأقل.";
        if (days > MAX_BORROW_DAYS) return "مدة الاستعارة كبيرة جداً (الحد الأقصى " + MAX_BORROW_DAYS + " يوماً).";
        return null;
    }

    public static String validateRecordId(String recordId) {
        if (recordId == null || recordId.trim().isEmpty()) {
            return "رقم السجل لا يمكن أن يكون فارغاً.";
        }
        if (!recordId.trim().matches("R[0-9]+")) {
            return "رقم السجل يجب أن يبدأ بـ R متبوعاً بأرقام (مثل: R1، R15).";
        }
        return null;
    }

    public static String validateSearchIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return "أدخل رقم ISBN للبحث.";
        }
        if (isbn.trim().length() < ISBN_MIN_LEN) {
            return "رقم ISBN قصير جداً للبحث (الحد الأدنى " + ISBN_MIN_LEN + " أحرف).";
        }
        return null;
    }
}
