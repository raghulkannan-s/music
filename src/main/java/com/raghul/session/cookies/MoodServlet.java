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
            
        String userName = request.getParameter("userName");
        String currentMood = request.getParameter("mood");
        String favArtistInput = request.getParameter("favArtist");
        String favSongInput = request.getParameter("favSong");
        
        HttpSession session = request.getSession();
        if (currentMood != null && !currentMood.isEmpty()) {
            session.setAttribute("mood", currentMood);
        }
        String sessionMood = (String) session.getAttribute("mood");
        
        String favArtist = null;
        String favSong = null;
        Cookie[] cookies = request.getCookies();
        
        if (favArtistInput != null && !favArtistInput.isEmpty()) {
            Cookie artistCookie = new Cookie("favArtist", favArtistInput.replace(" ", "_"));
            artistCookie.setMaxAge(60 * 60 * 24 * 30); // Remember for 30 days
            response.addCookie(artistCookie);
            favArtist = favArtistInput;
        } 
        if (favSongInput != null && !favSongInput.isEmpty()) {
            Cookie songCookie = new Cookie("favSong", favSongInput.replace(" ", "_"));
            songCookie.setMaxAge(60 * 60 * 24 * 30); // Remember for 30 days
            response.addCookie(songCookie);
            favSong = favSongInput;
        }
        
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("favArtist") && (favArtist == null || favArtist.isEmpty())) {
                    favArtist = c.getValue().replace("_", " ");
                }
                if (c.getName().equals("favSong") && (favSong == null || favSong.isEmpty())) {
                    favSong = c.getValue().replace("_", " ");
                }
                if (c.getName().equals("userName") && (userName == null || userName.isEmpty())) {
                    userName = c.getValue().replace("_", " ");
                }
            }
        }
        
        if (userName != null && !userName.isEmpty()) {
            Cookie nameCookie = new Cookie("userName", userName.replace(" ", "_"));
            nameCookie.setMaxAge(60 * 60 * 24 * 30); // 30 days
            response.addCookie(nameCookie);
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
}
