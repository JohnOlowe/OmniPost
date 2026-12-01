package damjay.publicity.omnipost.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class AlumniMergeTest {
  @Test
  public void noNumberAndNotOnWhatsAppArePairTargets() {
    Member stub = stub("Campus Ada", "2348123456789");
    stub.id = 1;
    Member none = alumni("Ada Okafor", 10, 2);
    none.id = 2;
    none.phone = "";
    Member noWa = alumni("Ada Okafor", 10, 2);
    noWa.id = 3;
    noWa.phone = "2348031111111";
    noWa.notOnWhatsApp = true;
    Member otherFill = stub("", "2348090000000");
    otherFill.id = 4;
    assertTrue(AlumniMerge.isTarget(stub, none));
    assertTrue(AlumniMerge.isTarget(stub, noWa));
    assertFalse(AlumniMerge.isTarget(stub, otherFill));
    assertFalse(AlumniMerge.isTarget(stub, stub));
  }

  @Test
  public void defaultSuggestionsSurfaceNoNumberAndNotOnWhatsApp() {
    Member stub = stub("Campus Ada", "2348123456789");
    stub.id = 1;
    List<Member> roster = new ArrayList<>();
    roster.add(stub);
    Member none = alumni("Ada Okafor", 10, 2);
    none.id = 2;
    none.phone = "";
    roster.add(none);
    Member noWa = alumni("Tobi Ade", 3, 4);
    noWa.id = 3;
    noWa.notOnWhatsApp = true;
    roster.add(noWa);
    Member complete = alumni("Chioma Bello", 6, 8);
    complete.id = 4;
    roster.add(complete);
    List<AlumniMerge.Suggestion> got = AlumniMerge.suggest(stub, roster, "", 12);
    assertTrue(contains(got, none.id));
    assertTrue(contains(got, noWa.id));
    assertFalse(contains(got, stub.id));
  }

  @Test
  public void unnamedFillInStillListsNoNumberPeople() {
    Member stub = stub("", "2348123456789");
    stub.id = 1;
    Member none = alumni("Ada Okafor", 10, 2);
    none.id = 2;
    none.phone = "";
    List<Member> roster = new ArrayList<>();
    roster.add(stub);
    roster.add(none);
    List<AlumniMerge.Suggestion> got = AlumniMerge.suggest(stub, roster, "", 12);
    assertEquals(1, got.size());
    assertEquals(none.id, got.get(0).roster.id);
    assertTrue(got.get(0).noNumber);
  }

  @Test
  public void searchFindsADuplicateEvenWhenTheyAlreadyHaveANumber() {
    Member stub = stub("Campus Ada", "2348123456789");
    stub.id = 1;
    Member duplicate = alumni("Ada Okafor", 10, 2);
    duplicate.id = 5;
    duplicate.phone = "2348032222222";
    List<Member> roster = new ArrayList<>();
    roster.add(stub);
    roster.add(duplicate);
    List<AlumniMerge.Suggestion> got = AlumniMerge.suggest(stub, roster, "Okafor", 12);
    assertEquals(1, got.size());
    assertEquals(duplicate.id, got.get(0).roster.id);
  }

  @Test
  public void mergeFillsANoNumberCardAndKeepsTheBirthday() {
    Member keeper = alumni("Ada Okafor", 10, 2);
    keeper.phone = "";
    Member stub = stub("Campus Ada", "2348123456789");
    AlumniMerge.apply(keeper, stub, false);
    assertEquals("Ada Okafor", keeper.name);
    assertEquals("2348123456789", keeper.phone);
    assertEquals("2348123456789", keeper.originalPhone);
    assertEquals(10, keeper.birthMonth);
    assertEquals(2, keeper.birthDay);
    assertTrue(keeper.inGroup);
    assertFalse(keeper.notOnWhatsApp);
  }

  @Test
  public void mergeReplacesANumberNotOnWhatsAppAndLocksTheOriginal() {
    Member keeper = alumni("Ada Okafor", 10, 2);
    keeper.phone = "2348031111111";
    keeper.notOnWhatsApp = true;
    Member stub = stub("Campus Ada", "2348123456789");
    AlumniMerge.apply(keeper, stub, false);
    assertEquals("2348123456789", keeper.phone);
    assertEquals("2348031111111", keeper.originalPhone);
    assertFalse(keeper.notOnWhatsApp);
    assertTrue(keeper.inGroup);
    assertEquals("Ada Okafor", keeper.name);
  }

  @Test
  public void mergeCanKeepTheGroupNameWhenYouAsk() {
    Member keeper = alumni("Ada Okafor", 10, 2);
    keeper.phone = "";
    Member stub = stub("Campus Ada", "2348123456789");
    stub.firstName = "Campus";
    stub.lastName = "Ada";
    assertTrue(AlumniMerge.namesClash(keeper, stub));
    AlumniMerge.apply(keeper, stub, true);
    assertEquals("Campus Ada", keeper.name);
    assertEquals("Campus", keeper.firstName);
    assertEquals("Ada", keeper.lastName);
  }

  private static boolean contains(List<AlumniMerge.Suggestion> rows, long id) {
    for (AlumniMerge.Suggestion item : rows) {
      if (item.roster != null && item.roster.id == id) {
        return true;
      }
    }
    return false;
  }

  private static Member stub(String name, String phone) {
    Member member = new Member();
    member.kind = Member.KIND_ALUMNI;
    member.name = name;
    member.phone = phone;
    member.inGroup = true;
    return member;
  }

  private static Member alumni(String name, int month, int day) {
    Member member = new Member();
    member.kind = Member.KIND_ALUMNI;
    member.name = name;
    member.birthMonth = month;
    member.birthDay = day;
    member.phone = "2348031234567";
    return member;
  }
}
