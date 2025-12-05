package com.musicplayer.protocol;

/**
 * Communication protocol between client and server
 */
public class Protocol {
    // Commands from client to server
    public static final String LIST_TRACKS = "LIST_TRACKS";
    public static final String GET_TRACK = "GET_TRACK";
    public static final String STREAM = "STREAM";
    public static final String DISCONNECT = "DISCONNECT";
    
    // Response codes
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final String END = "END";
    
    // Separators
    public static final String SEPARATOR = "|";
    public static final String LINE_END = "\n";
}
