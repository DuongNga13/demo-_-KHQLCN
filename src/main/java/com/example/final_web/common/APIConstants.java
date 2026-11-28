package com.example.final_web.common;

public final class APIConstants {
    private APIConstants() {}

    public static final String API_PREFIX = "/api/v1";

    public static final String AUTH_API = API_PREFIX + "/auth";
    public static final String USERS_API = API_PREFIX + "/users";
    public static final String STUDENTS_API = API_PREFIX + "/students";
    public static final String COURSES_API = API_PREFIX + "/courses";
    public static final String PROJECTS_API = API_PREFIX + "/projects";
    public static final String GUIDANCE_API = API_PREFIX + "/guidance";
    public static final String PUBLICATIONS_API = API_PREFIX + "/publications";
    public static final String CONFERENCES_API = API_PREFIX + "/conferences";
    public static final String DASHBOARD_API = API_PREFIX + "/dashboard";
    public static final String LECTURERS_API = API_PREFIX + "/lecturers";
    public static final String CANDIDATES_API = API_PREFIX + "/candidates";
    public static final String NOTIFICATIONS_API = API_PREFIX + "/notifications";

    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIRECTION = "desc";
}
