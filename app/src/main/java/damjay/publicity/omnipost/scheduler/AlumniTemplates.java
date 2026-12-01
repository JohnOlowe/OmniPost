package damjay.publicity.omnipost.scheduler;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Editable alumni captions. Tokens: {who} {first} {month} {nth} {officer} {role}
 * {intro} {independence} {birthday} {when} {picture} {post}
 */
public final class AlumniTemplates {
  public static final String OFFICER = "officer";
  public static final String ROLE = "role";
  public static final String MALE_TITLE = "male_title";
  public static final String FEMALE_TITLE = "female_title";
  public static final String INTRO = "intro";
  public static final String HNM = "hnm";
  public static final String HNM_B = "hnm_b";
  public static final String HNM_C = "hnm_c";
  public static final String DETAILS = "details";
  public static final String FILL = "fill";
  public static final String PHOTO = "photo";
  public static final String GROUP = "group";
  public static final String INFO = "info";

  public static final String[] KEYS = {
    OFFICER, ROLE, MALE_TITLE, FEMALE_TITLE, INTRO, HNM, HNM_B, HNM_C, DETAILS, FILL, PHOTO, GROUP, INFO
  };

  private AlumniTemplates() {}

  public static String label(String key) {
    if (OFFICER.equals(key)) {
      return "Officer name";
    }
    if (ROLE.equals(key)) {
      return "Role line";
    }
    if (MALE_TITLE.equals(key)) {
      return "Male title (Mr)";
    }
    if (FEMALE_TITLE.equals(key)) {
      return "Female title (Ma)";
    }
    if (INTRO.equals(key)) {
      return "First hello";
    }
    if (HNM.equals(key)) {
      return "Happy New Month A";
    }
    if (HNM_B.equals(key)) {
      return "Happy New Month B";
    }
    if (HNM_C.equals(key)) {
      return "Happy New Month C";
    }
    if (DETAILS.equals(key)) {
      return "Ask for details";
    }
    if (FILL.equals(key)) {
      return "Ask Fill in";
    }
    if (PHOTO.equals(key)) {
      return "Picture reminder";
    }
    if (GROUP.equals(key)) {
      return "Group Happy New Month";
    }
    if (INFO.equals(key)) {
      return "Copy info";
    }
    return key == null ? "" : key;
  }

  public static String hint(String key) {
    if (OFFICER.equals(key) || ROLE.equals(key)) {
      return "Used wherever a caption has {officer} or {role}.";
    }
    if (INTRO.equals(key)) {
      return "Only on the first personal DM. Leave {intro} in a caption to place it.";
    }
    if (DETAILS.equals(key)) {
      return "Second message: picture, birth date, how they want the name written.";
    }
    if (FILL.equals(key)) {
      return "Sent to group numbers still missing a name or birthday. Copy, open WhatsApp, mark I've sent.";
    }
    if (PHOTO.equals(key)) {
      return "Follow-up if they have not sent a picture yet.";
    }
    if (GROUP.equals(key)) {
      return "{independence} becomes the Independence Day line in October, or a full stop.";
    }
    if (INFO.equals(key)) {
      return "What Copy info pastes for the designer. {when} is Today / Tomorrow / 12th of October. {picture} is No Picture or Attached Picture. {post} is Group or Personal only.";
    }
    return "{who} {dear} {formal} {titled} {title_only} {first} {last} {full} {title} {title_lc} {month} {nth} {officer} {role} {intro} {birthday} {independence} {when} {picture} {post}";
  }

  public static String fallback(String key) {
    if (OFFICER.equals(key)) {
      return AlumniCopy.OFFICER;
    }
    if (ROLE.equals(key)) {
      return AlumniCopy.ROLE;
    }
    if (MALE_TITLE.equals(key)) {
      return "Mr";
    }
    if (FEMALE_TITLE.equals(key)) {
      return "Ma";
    }
    if (INTRO.equals(key)) {
      return "I am {officer}, the new Alumni Relations Officer of FSFUI. Part of my joy this tenure is staying in touch with our alumni personally, so you will be hearing from me from time to time.\n";
    }
    if (HNM.equals(key)) {
      return "Happy New Month, {who}! 🎉\n\n"
        + "{intro}*Welcome to the month of {month}!* 🍂✨\n\n"
        + "As you step into the {nth} month of the year, we pray this becomes a season of abundant increase for you. May this be a month of much better days and overwhelming favour!\n\n"
        + "We pray that your commitment to God grows even stronger this month, and that guiding presence stays with you through the rest of the year.\n\n"
        + "Happy New Month from all of us at FSFUI! ❤️\n\n"
        + "Welcome to {month}. The Lord bless and keep you and your family this month. ❤️";
    }
    if (HNM_B.equals(key)) {
      return "Happy New Month, {who}! 🎉\n\n"
        + "{intro}*Happy New Month, and welcome to {month}!* ✨🍂\n\n"
        + "As {month} opens, we pray this becomes a season of abundant increase for you — much better days and overwhelming favour.\n\n"
        + "May your walk with God grow even deeper this month, and may His guiding presence stay with you through the rest of the year.\n\n"
        + "Happy New Month from all of us at FSFUI! ❤️\n\n"
        + "Welcome to {month}. The Lord bless and keep you and your family this month. ❤️";
    }
    if (HNM_C.equals(key)) {
      return "Happy New Month, {who}! 🎉\n\n"
        + "{intro}*Welcome into {month}!* 🍂\n\n"
        + "We pray this {nth} month is a season of increase for you: better days, overflowing favour, and a stronger walk with God.\n\n"
        + "May His presence keep you and yours through the rest of the year.\n\n"
        + "Happy New Month from everyone at FSFUI! ❤️\n\n"
        + "Welcome to {month}. The Lord bless and keep you and your family this month. ❤️";
    }
    if (DETAILS.equals(key)) {
      return "Good day {who},\n\n"
        + "We would love to celebrate you specially in the alumni family as we always do. Kindly send me a lovely picture of yourself at your convenience, and do confirm your birth date and how you would like your name written.\n\n"
        + "The Lord bless you and give you a beautiful {month}. ❤️";
    }
    if (FILL.equals(key)) {
      return "Good day {who},\n\n"
        + "I am writing from the FSFUI Alumni group. Your number is on the desk, but I do not yet have your name and details.\n\n"
        + "Kindly send your full name (how you would like it written), your birth date, and a lovely picture of yourself when you can.\n\n"
        + "The Lord bless you. ❤️";
    }
    if (PHOTO.equals(key)) {
      return "Good day {who}, just a gentle reminder about the picture for your birthday celebration. 🙏🏽\n\n"
        + "Kindly send it in when you can, so we can have everything ready in good time. God bless you! ❤️";
    }
    if (GROUP.equals(key)) {
      return "Happy New Month, dear FSFUI Alumni! 🎉🙏🏽\n\n"
        + "Welcome to {month}{independence}\n\n"
        + "This is my first official greeting to you as your Alumni Relations Officer, and it comes with gratitude. Thank you for the love and support you constantly show the house.\n\n"
        + "May the Lord keep you, your families, and all that concerns you this month. Expect to hear from me as we celebrate God's goodness in your lives.\n\n"
        + "God bless you richly. ❤️\n\n"
        + "_{officer}\n{role}_";
    }
    if (INFO.equals(key)) {
      return "Name: {name}\n\nBirthday: {when}\n\n{picture}\n\n{post}";
    }
    return "";
  }

  public static String pick(Map<String, String> bag, String key) {
    if (bag != null) {
      String custom = bag.get(key);
      if (custom != null && !custom.trim().isEmpty()) {
        return custom;
      }
    }
    return fallback(key);
  }

  public static Map<String, String> defaults() {
    Map<String, String> out = new LinkedHashMap<>();
    for (String key : KEYS) {
      out.put(key, fallback(key));
    }
    return out;
  }

  public static String hnmKey(Member member) {
    int v = AlumniCopy.variant(member);
    if (v == 1) {
      return HNM_B;
    }
    if (v == 2) {
      return HNM_C;
    }
    return HNM;
  }

  public static String fill(
    String template,
    Member member,
    int month1to12,
    Calendar now,
    Map<String, String> bag) {
    return fill(template, member, month1to12, now, bag, null);
  }

  public static String fill(
    String template,
    Member member,
    int month1to12,
    Calendar now,
    Map<String, String> bag,
    List<AlumniAddress> addresses) {
    if (template == null || template.isEmpty()) {
      return "";
    }
    Map<String, String> tokens = AlumniCopy.personTokens(member, bag, addresses);
    String who = tokens.get("who");
    if (who == null || who.isEmpty()) {
      tokens.put("who", "friend");
    }
    tokens.put("month", AlumniCopy.monthName(month1to12, now));
    tokens.put("nth", DateUtils.ordinal(month1to12));
    tokens.put("independence", month1to12 == 10
      ? ", and happy Independence Day to us all. 🇳🇬"
      : ".");
    tokens.put("birthday", member != null && member.birthMonth == month1to12
      ? "And what a month to start with: it's your birthday month! 🎉✨"
      : "");
    tokens.put("when", member == null
      ? ""
      : DateUtils.flyerWhen(member.birthMonth, member.birthDay, now));
    tokens.put("picture", AlumniDesk.pictureLine(member));
    tokens.put("post", AlumniDesk.postLine(member));
    tokens.put("intro", "");
    String intro = "";
    if (member != null && !member.introduced) {
      intro = CaptionVars.expand(pick(bag, INTRO), tokens, now, now, now, now);
      intro = squeeze(intro);
    }
    if (intro.isEmpty()) {
      tokens.put("intro", "");
    } else {
      tokens.put("intro", intro + "\n\n");
    }
    return squeeze(CaptionVars.expand(template, tokens, now, now, now, now));
  }

  static String squeeze(String text) {
    if (text == null) {
      return "";
    }
    String t = text.replace("\r\n", "\n").trim();
    while (t.contains("\n\n\n")) {
      t = t.replace("\n\n\n", "\n\n");
    }
    return t.trim();
  }
}
