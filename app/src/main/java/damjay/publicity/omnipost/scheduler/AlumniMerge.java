package damjay.publicity.omnipost.scheduler;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One card from a Fill-in group number and someone already on the desk:
 * no number, not on WhatsApp, or a second contact.
 */
public final class AlumniMerge {
  private AlumniMerge() {}

  public static final class Suggestion {
    public Member roster;
    public int score;
    public boolean noNumber;
    public boolean notOnWhatsApp;
    public boolean birthdaySame;
    public boolean birthdayClash;
  }

  public static boolean isTarget(Member stub, Member candidate) {
    if (stub == null || candidate == null || candidate.id == stub.id) {
      return false;
    }
    if (!Member.isAlumni(candidate)) {
      return false;
    }
    return !AlumniDesk.fillInQueue(candidate) || AlumniDesk.hasUsableName(candidate);
  }

  public static boolean namesClash(Member keeper, Member stub) {
    return AlumniDesk.hasUsableName(keeper)
      && AlumniDesk.hasUsableName(stub)
      && AlumniSheet.namesDiffer(AlumniDesk.cardName(keeper), AlumniDesk.cardName(stub));
  }

  public static List<Suggestion> suggest(Member stub, List<Member> roster, String query, int limit) {
    List<Suggestion> named = new ArrayList<>();
    List<Suggestion> orphans = new ArrayList<>();
    if (stub == null || roster == null) {
      return named;
    }
    String q = query == null ? "" : query.trim();
    boolean searching = !q.isEmpty();
    for (Member candidate : roster) {
      if (!isTarget(stub, candidate)) {
        continue;
      }
      if (searching && !BirthdayHorizon.nameMatches(candidate, q)) {
        continue;
      }
      Suggestion item = describe(stub, candidate);
      boolean orphan = item.noNumber || item.notOnWhatsApp;
      if (item.score > 0) {
        named.add(item);
      } else if (orphan || searching) {
        orphans.add(item);
      }
    }
    Collections.sort(named, Comparator.comparingInt((Suggestion s) -> s.score).reversed());
    Collections.sort(orphans, (a, b) -> {
      int left = a.noNumber ? 0 : a.notOnWhatsApp ? 1 : 2;
      int right = b.noNumber ? 0 : b.notOnWhatsApp ? 1 : 2;
      if (left != right) {
        return left - right;
      }
      String an = AlumniDesk.cardName(a.roster);
      String bn = AlumniDesk.cardName(b.roster);
      return an.compareToIgnoreCase(bn);
    });
    List<Suggestion> out = new ArrayList<>();
    Set<Long> seen = new HashSet<>();
    addAll(out, seen, named);
    addAll(out, seen, orphans);
    int cap = limit < 1 ? 12 : limit;
    if (out.size() > cap) {
      return new ArrayList<>(out.subList(0, cap));
    }
    return out;
  }

  public static void apply(Member keeper, Member stub, boolean useStubName) {
    if (keeper == null || stub == null) {
      return;
    }
    AlumniDesk.rememberOriginalPhone(keeper);
    String group = AlumniDesk.storePhone(stub.phone);
    if (!group.isEmpty()) {
      keeper.phone = group;
    }
    AlumniDesk.rememberOriginalPhone(keeper);
    keeper.inGroup = true;
    keeper.notOnWhatsApp = false;
    if ((keeper.birthMonth < 1 || keeper.birthDay < 1)
        && stub.birthMonth > 0
        && stub.birthDay > 0) {
      keeper.birthMonth = stub.birthMonth;
      keeper.birthDay = stub.birthDay;
    }
    boolean takeName = AlumniDesk.hasUsableName(stub)
      && (useStubName || !AlumniDesk.hasUsableName(keeper));
    if (takeName) {
      keeper.name = stub.name == null ? "" : stub.name.trim();
      if (filled(stub.firstName)) {
        keeper.firstName = stub.firstName.trim();
      }
      if (filled(stub.lastName)) {
        keeper.lastName = stub.lastName.trim();
      }
    } else {
      if (!filled(keeper.firstName) && filled(stub.firstName)) {
        keeper.firstName = stub.firstName.trim();
      }
      if (!filled(keeper.lastName) && filled(stub.lastName)) {
        keeper.lastName = stub.lastName.trim();
      }
    }
    if (!filled(keeper.gender) && filled(stub.gender)) {
      keeper.gender = stub.gender.trim();
    }
    if (!filled(keeper.email) && filled(stub.email)) {
      keeper.email = stub.email.trim();
    }
    if (!filled(keeper.honorific) && filled(stub.honorific)) {
      keeper.honorific = stub.honorific.trim();
    }
    if (!filled(keeper.captionHnm) && filled(stub.captionHnm)) {
      keeper.captionHnm = stub.captionHnm;
    }
    if (!filled(keeper.captionDetails) && filled(stub.captionDetails)) {
      keeper.captionDetails = stub.captionDetails;
    }
    if (!filled(keeper.captionInfo) && filled(stub.captionInfo)) {
      keeper.captionInfo = stub.captionInfo;
    }
    if (!filled(keeper.photoStatus) && filled(stub.photoStatus)) {
      keeper.photoStatus = stub.photoStatus;
    }
    keeper.introduced = keeper.introduced || stub.introduced;
    keeper.contactSaved = keeper.contactSaved || stub.contactSaved;
    keeper.personalOnly = keeper.personalOnly || stub.personalOnly;
  }

  private static Suggestion describe(Member stub, Member candidate) {
    Suggestion item = new Suggestion();
    item.roster = candidate;
    item.noNumber = !AlumniDesk.hasPhone(candidate);
    item.notOnWhatsApp = candidate.notOnWhatsApp && AlumniDesk.hasPhone(candidate);
    if (AlumniDesk.hasUsableName(stub) && AlumniDesk.hasUsableName(candidate)) {
      AlumniMatch.Suggestion named = AlumniMatch.score(
        AlumniDesk.cardName(stub),
        stub.birthMonth,
        stub.birthDay,
        candidate);
      item.score = named.score;
      item.birthdaySame = named.birthdaySame;
      item.birthdayClash = named.birthdayClash;
    }
    return item;
  }

  private static void addAll(List<Suggestion> out, Set<Long> seen, List<Suggestion> source) {
    for (Suggestion item : source) {
      if (item == null || item.roster == null || seen.contains(item.roster.id)) {
        continue;
      }
      seen.add(item.roster.id);
      out.add(item);
    }
  }

  private static boolean filled(String value) {
    return value != null && !value.trim().isEmpty();
  }
}
