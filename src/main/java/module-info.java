module com.example.quizmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    // iTextPDF এর জন্য প্রয়োজনীয় মডিউলগুলো যোগ করা হয়েছে
    requires kernel;
    requires layout;
    requires io; // io মডিউলটি ফাইল হ্যান্ডেলিং এর জন্য kernel এবং layout এর প্রয়োজন হয়

    // Gson কে com.example.quizmanager প্যাকেজ অ্যাক্সেস করার অনুমতি দেওয়া
    opens com.example.quizmanager to com.google.gson, javafx.fxml;

    exports com.example.quizmanager;
}
