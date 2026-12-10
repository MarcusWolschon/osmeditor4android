package de.blau.android.osm;

import static de.blau.android.contract.Constants.LOG_TAG_LEN;

import java.io.IOException;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import android.util.Log;
import androidx.annotation.NonNull;

/**
 * Class for OSM API 0.6 user details
 * 
 * display name and message counts is the only thing that is interesting for now
 * 
 * @author simon
 *
 */
public class UserDetails {
    private static final int    TAG_LEN   = Math.min(LOG_TAG_LEN, UserDetails.class.getSimpleName().length());
    private static final String DEBUG_TAG = UserDetails.class.getSimpleName().substring(0, TAG_LEN);

    private static final String SENT_ELEMENT          = "sent";
    private static final String UNREAD_ATTR           = "unread";
    private static final String COUNT_ATTR            = "count";
    private static final String RECEIVED_ELEMENT      = "received";
    private static final String MESSAGES_ELEMENT      = "messages";
    private static final String NOTIFICATIONS_ELEMENT = "notifications";
    private static final String USER_ELEMENT          = "user";
    private static final String DISPLAY_NAME_ATTR     = "display_name";

    private String displayName         = "unknown";
    private int    receivedMessages    = 0;
    private int    unreadMessages      = 0;
    private int    sentMessages        = 0;
    private int    unreadNotifications = 0;

    /**
     * @return the display_name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @param displayName the display name to set
     */
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return the received messages
     */
    public int getReceivedMessages() {
        return receivedMessages;
    }

    /**
     * @param received the received messages to set
     */
    public void setReceivedMessages(int received) {
        receivedMessages = received;
    }

    /**
     * @return the unread messages
     */
    public int getUnreadMessages() {
        return unreadMessages;
    }

    /**
     * @param unread the unread messages to set
     */
    public void setUnreadMessages(int unread) {
        unreadMessages = unread;
    }

    /**
     * @return the sent messages
     */
    public int getSentMessages() {
        return sentMessages;
    }

    /**
     * @param sent the sent messages to set
     */
    public void setSentMessages(int sent) {
        sentMessages = sent;
    }

    /**
     * @return the unread notifications count
     */
    public int getUnreadNotifications() {
        return unreadNotifications;
    }

    /**
     * @param unread the unread notifications count to set
     */
    public void setUnreadNotifications(int unread) {
        unreadNotifications = unread;
    }

    /**
     * Parse the incoming UserDetails 
     * 
     * @param parser the parser instance
     * @return an UserDetails object
     * @throws NumberFormatException
     * @throws XmlPullParserException
     * @throws IOException
     */
    @NonNull
    static UserDetails fromXml(@NonNull XmlPullParser parser) throws NumberFormatException, XmlPullParserException, IOException {
        int eventType;
        UserDetails result = new UserDetails();
        boolean messages = false;
        while ((eventType = parser.next()) != XmlPullParser.END_DOCUMENT) {
            String tagName = parser.getName();
            if (eventType == XmlPullParser.START_TAG && USER_ELEMENT.equals(tagName)) {
                result.setDisplayName(parser.getAttributeValue(null, DISPLAY_NAME_ATTR));
                Log.d(DEBUG_TAG, "getUserDetails display name " + result.getDisplayName());
            }
            if (eventType == XmlPullParser.START_TAG && MESSAGES_ELEMENT.equals(tagName)) {
                messages = true;
            }
            if (eventType == XmlPullParser.END_TAG && MESSAGES_ELEMENT.equals(tagName)) {
                messages = false;
            }
            if (messages) {
                if (eventType == XmlPullParser.START_TAG && RECEIVED_ELEMENT.equals(tagName)) {
                    result.setReceivedMessages(getIntAttribute(parser, COUNT_ATTR));
                    Log.d(DEBUG_TAG, "getUserDetails received " + result.getReceivedMessages());
                    result.setUnreadMessages(getIntAttribute(parser, UNREAD_ATTR));
                    Log.d(DEBUG_TAG, "getUserDetails unread " + result.getUnreadMessages());
                }
                if (eventType == XmlPullParser.START_TAG && SENT_ELEMENT.equals(tagName)) {
                    result.setSentMessages(getIntAttribute(parser, COUNT_ATTR));
                    Log.d(DEBUG_TAG, "getUserDetails sent " + result.getSentMessages());
                }
            }
            if (eventType == XmlPullParser.START_TAG && NOTIFICATIONS_ELEMENT.equals(tagName)) {
                result.setUnreadNotifications(getIntAttribute(parser, UNREAD_ATTR));
            }
        }
        return result;
    }

    /**
     * Get an int value from an attribute
     * 
     * @param parser the parser instance
     * @param attr the attribute name
     * @return the value or 0 if it can't be found or is invalid
     */
    private static int getIntAttribute(@NonNull XmlPullParser parser, @NonNull String attr) {
        String value = parser.getAttributeValue(null, attr);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException nfex) {
                Log.e(DEBUG_TAG, "Illegal " + attr + " value " + value, nfex);
            }
        }
        return 0;
    }
}
