package damjay.publicity.omnipost.scheduler;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * WhatsApp group dump. The usual export is CSV: number, Name, Push Name.
 * Name is the phone-book contact (empty if they are not saved). Push Name
 * is whatever they set in WhatsApp. Contact name wins; otherwise push name.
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
    String raw = text;
    if (!raw.isEmpty() && raw.charAt(0) == '\uFEFF') {
      raw = raw.substring(1);
    }
    char delim = AlumniSheet.detectDelim(raw);
    String[] lines = raw.split("\\r?\\n", -1);
    int[] cols = null;
    boolean tabular = false;
    int parsed = 0;
    for (String line : lines) {
      if (line == null) {
        continue;
      }
      String trimmed = line.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      List<String> cells = AlumniSheet.split(trimmed, delim);
      if (cols == null && looksLikeHeader(cells)) {
        cols = mapHeader(cells);
        tabular = true;
        continue;
      }
      if (cols == null) {
        int[] guessed = defaultMap(cells);
        if (guessed != null) {
          cols = guessed;
          tabular = true;
        }
      }
      if (tabular && cols != null) {
        Hit hit = fromCells(cells, cols);
        if (hit != null) {
          parsed++;
          if (!out.containsKey(hit.digits)) {
            out.put(hit.digits, hit);
          }
          continue;
        }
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
      for (String token : raw.split("[\\s,;]+")) {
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

  private static Hit fromCells(List<String> cells, int[] cols) {
    String digits = AlumniDesk.storePhone(cell(cells, cols[0]));
    if (digits.isEmpty()) {
      return null;
    }
    String contact = cell(cells, cols[1]);
    String push = cell(cells, cols[2]);
    Hit hit = new Hit();
    hit.digits = digits;
    if (AlumniDesk.hasLetter(contact)) {
      hit.name = contact.trim();
    } else if (AlumniDesk.hasLetter(push)) {
      hit.name = push.trim();
    }
    return hit;
  }

  private static boolean looksLikeHeader(List<String> cells) {
    boolean number = false;
    boolean name = false;
    boolean push = false;
    if (cells == null) {
      return false;
    }
    for (String cell : cells) {
      String n = norm(cell);
      if (n.equals("push name") || n.equals("pushname") || n.equals("push")) {
        push = true;
      } else if (n.equals("number") || n.equals("phone") || n.equals("phone number")) {
        number = true;
      } else if (n.equals("name") || n.equals("contact name") || n.equals("contact")) {
        name = true;
      }
    }
    return number && (name || push);
  }

  private static int[] mapHeader(List<String> cells) {
    int number = -1;
    int name = -1;
    int push = -1;
    for (int i = 0; i < cells.size(); i++) {
      String n = norm(cells.get(i));
      if ((n.equals("push name") || n.equals("pushname") || n.equals("push")) && push < 0) {
        push = i;
      } else if ((n.equals("number") || n.equals("phone") || n.equals("phone number"))
          && number < 0) {
        number = i;
      } else if ((n.equals("name") || n.equals("contact name") || n.equals("contact"))
          && name < 0) {
        name = i;
      }
    }
    if (number < 0) {
      number = 0;
    }
    return new int[] {number, name, push};
  }

  /** First cell is already a number → number, Name, Push Name. */
  private static int[] defaultMap(List<String> cells) {
    if (cells == null || cells.isEmpty()) {
      return null;
    }
    if (AlumniDesk.storePhone(cell(cells, 0)).isEmpty()) {
      return null;
    }
    return new int[] {0, 1, 2};
  }

  private static String cell(List<String> cells, int index) {
    if (cells == null || index < 0 || index >= cells.size()) {
      return "";
    }
    String value = cells.get(index);
    return value == null ? "" : value.trim();
  }

  private static String norm(String cell) {
    return cell == null ? "" : cell.trim().toLowerCase(Locale.US);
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
    if (!AlumniDesk.hasLetter(name)
        || name.equalsIgnoreCase("name")
        || name.equalsIgnoreCase("phone")
        || name.equalsIgnoreCase("number")
        || name.equalsIgnoreCase("push name")) {
      return "";
    }
    return name;
  }
}
