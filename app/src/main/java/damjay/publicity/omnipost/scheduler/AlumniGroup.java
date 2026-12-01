package damjay.publicity.omnipost.scheduler;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * WhatsApp group number dump: match existing alumni, flag who is in the
 * group, and mint cards for numbers the roster does not have yet.
 */
public final class AlumniGroup {
  private AlumniGroup() {}

  public static final class Hit {
    public String digits = "";
    public String name = "";
  }

  public static List<Hit> parse(String text) {
    Map<String, Hit> out = new LinkedHashMap<>();
    if (text == null || text.trim().isEmpty()) {
      return new ArrayList<>();
    }
    String[] lines = text.split("\\r?\\n");
    int parsed = 0;
    for (String line : lines) {
      if (line == null) {
        continue;
      }
      String trimmed = line.trim();
      if (trimmed.isEmpty() || isHeader(trimmed)) {
        continue;
      }
      List<String> phones = phonesIn(trimmed);
      if (phones.isEmpty()) {
        continue;
      }
      parsed++;
      String name = leftoverName(trimmed);
      for (String digits : phones) {
        if (out.containsKey(digits)) {
          continue;
        }
        Hit hit = new Hit();
        hit.digits = digits;
        hit.name = name;
        out.put(digits, hit);
      }
    }
    if (parsed == 0) {
      for (String token : text.split("[\\s,;]+")) {
        String digits = AlumniDesk.storePhone(token);
        if (digits.isEmpty() || out.containsKey(digits)) {
          continue;
        }
        Hit hit = new Hit();
        hit.digits = digits;
        out.put(digits, hit);
      }
    }
    return new ArrayList<>(out.values());
  }

  public static boolean sameNumber(Member member, String digits) {
    if (member == null || digits == null || digits.isEmpty()) {
      return false;
    }
    return digits.equals(AlumniDesk.whatsAppDigits(member.phone))
      || digits.equals(AlumniDesk.whatsAppDigits(member.originalPhone));
  }

  public static Member match(List<Member> roster, String digits) {
    if (roster == null || digits == null || digits.isEmpty()) {
      return null;
    }
    Member alumni = null;
    for (Member member : roster) {
      if (!sameNumber(member, digits)) {
        continue;
      }
      if (Member.isAlumni(member)) {
        return member;
      }
      if (alumni == null) {
        alumni = member;
      }
    }
    return alumni;
  }

  public static Member stub(Hit hit) {
    Member member = new Member();
    member.kind = Member.KIND_ALUMNI;
    member.inGroup = true;
    if (hit != null) {
      member.phone = hit.digits == null ? "" : hit.digits;
      member.originalPhone = member.phone;
      applyName(member, hit.name);
    }
    return member;
  }

  static void applyName(Member member, String raw) {
    if (member == null) {
      return;
    }
    String name = raw == null ? "" : raw.trim();
    if (!AlumniDesk.hasLetter(name)) {
      return;
    }
    member.name = name;
    int space = name.indexOf(' ');
    if (space <= 0 || space >= name.length() - 1) {
      member.firstName = name;
      return;
    }
    member.firstName = name.substring(0, space).trim();
    member.lastName = name.substring(space + 1).trim();
  }

  private static boolean isHeader(String line) {
    String lower = line.toLowerCase(Locale.US);
    if (lower.contains("phone") && (lower.contains("name") || lower.contains("number"))) {
      return phonesIn(line).isEmpty();
    }
    return false;
  }

  private static List<String> phonesIn(String line) {
    List<String> out = new ArrayList<>();
    int i = 0;
    int n = line.length();
    while (i < n) {
      char c = line.charAt(i);
      if (c != '+' && (c < '0' || c > '9')) {
        i++;
        continue;
      }
      int k = i;
      int digits = 0;
      if (line.charAt(k) == '+') {
        k++;
      }
      while (k < n) {
        char x = line.charAt(k);
        if (x >= '0' && x <= '9') {
          digits++;
          k++;
        } else if (x == ' ' || x == '-' || x == '(' || x == ')' || x == '.') {
          k++;
        } else {
          break;
        }
      }
      if (digits >= 10 && digits <= 15) {
        String stored = AlumniDesk.storePhone(line.substring(i, k));
        if (!stored.isEmpty()) {
          out.add(stored);
        }
      }
      i = Math.max(k, i + 1);
    }
    return out;
  }

  private static String leftoverName(String line) {
    String stripped = line;
    for (String phone : phonesIn(line)) {
      stripped = stripped.replace(phone, " ");
    }
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < stripped.length(); i++) {
      char c = stripped.charAt(i);
      if (c == '"' || c == '\'' || c == ',' || c == ';' || c == '+' || c == '(' || c == ')') {
        out.append(' ');
        continue;
      }
      if (c >= '0' && c <= '9') {
        continue;
      }
      out.append(c);
    }
    String name = out.toString().replaceAll("\\s+", " ").trim();
    if (!AlumniDesk.hasLetter(name) || name.equalsIgnoreCase("name") || name.equalsIgnoreCase("phone")) {
      return "";
    }
    return name;
  }
}
