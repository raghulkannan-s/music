package com.raghul.session.cookies;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

@WebServlet("/mood")
public class MoodServlet extends HttpServlet {

    private static final int COOKIE_MAX_AGE = 60 * 60 * 24 * 30;
    private static final String COOKIE_USER_NAME = "userName";
    private static final String COOKIE_FAV_ARTIST = "favArtist";
    private static final String COOKIE_FAV_SONG = "favSong";
    private static final String SESSION_MOOD = "mood";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    private void processRequest(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
            
        String userName = getParam(request, "userName");
        String currentMood = getParam(request, "mood");
        String favArtistInput = getParam(request, "favArtist");
        String favSongInput = getParam(request, "favSong");
        
        HttpSession session = request.getSession();
        if (!isBlank(currentMood)) {
            session.setAttribute(SESSION_MOOD, currentMood);
        }
        String sessionMood = (String) session.getAttribute(SESSION_MOOD);
        
        Cookie[] cookies = request.getCookies();
        String favArtist = getCookieValue(cookies, COOKIE_FAV_ARTIST);
        String favSong = getCookieValue(cookies, COOKIE_FAV_SONG);
        String storedUserName = getCookieValue(cookies, COOKIE_USER_NAME);
        
        if (!isBlank(favArtistInput)) {
            favArtist = favArtistInput;
            addCookie(response, COOKIE_FAV_ARTIST, favArtist);
        } 
        if (!isBlank(favSongInput)) {
            favSong = favSongInput;
            addCookie(response, COOKIE_FAV_SONG, favSong);
        }
        
        if (isBlank(userName)) {
            userName = storedUserName;
        }
        
        if (!isBlank(userName)) {
            addCookie(response, COOKIE_USER_NAME, userName);
        }
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("userName", userName != null ? userName : "");
        jsonResponse.addProperty("sessionMood", sessionMood != null ? sessionMood : "");
        jsonResponse.addProperty("favArtist", favArtist != null ? favArtist : "");
        jsonResponse.addProperty("favSong", favSong != null ? favSong : "");
        
        try (PrintWriter out = response.getWriter()) {
            out.print(new Gson().toJson(jsonResponse));
            out.flush();
        }
    }

    private String getParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return isBlank(value) ? null : value.trim();
    }

    private String getCookieValue(Cookie[] cookies, String name) {
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return decodeCookie(cookie.getValue());
            }
        }
        return null;
    }

    private void addCookie(HttpServletResponse response, String name, String value) {
        Cookie cookie = new Cookie(name, encodeCookie(value));
        cookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(cookie);
    }

    private String encodeCookie(String value) {
        return value == null ? "" : value.replace(" ", "_");
    }

    private String decodeCookie(String value) {
        return value == null ? null : value.replace("_", " ");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
