package damjay.publicity.omnipost.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import damjay.publicity.omnipost.data.entity.Member;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class AlumniGroupTest {
  @Test
  public void parseReadsQuotedNumberNamePushNameCsv() {
    List<AlumniGroup.Hit> hits = AlumniGroup.parse(
      "\"number\", \"Name\", \"Push Name\"\n"
        + "2348123456789,Ada Okafor,Ada\n"
        + "\"2348090000000\",\"\",\"Campus Ada\"\n"
        + "13124567890,,\n");
    assertEquals(3, hits.size());
    assertEquals("2348123456789", hits.get(0).digits);
    assertEquals("Ada Okafor", hits.get(0).name);
    assertEquals("2348090000000", hits.get(1).digits);
    assertEquals("Campus Ada", hits.get(1).name);
    assertEquals("13124567890", hits.get(2).digits);
    assertEquals("", hits.get(2).name);
  }

  @Test
  public void contactNameWinsOverPushName() {
    List<AlumniGroup.Hit> hits = AlumniGroup.parse(
      "number,Name,Push Name\n2348011111111,Tobi Ade,tobi123\n");
    assertEquals(1, hits.size());
    assertEquals("Tobi Ade", hits.get(0).name);
  }

  @Test
  public void parseReadsNamesAndLocalNigerianNumbers() {
    List<AlumniGroup.Hit> hits = AlumniGroup.parse(
      "Name,Phone\n"
        + "Ada Okafor,+234 803 123 4567\n"
        + "08031234568\n"
        + "Tobi Ade\t2348011111111\n");
    assertEquals(3, hits.size());
    assertEquals("2348031234567", hits.get(0).digits);
    assertEquals("Ada Okafor", hits.get(0).name);
    assertEquals("2348031234568", hits.get(1).digits);
    assertEquals("2348011111111", hits.get(2).digits);
    assertEquals("Tobi Ade", hits.get(2).name);
  }

  @Test
  public void parseKeepsUsNumbersAndDedupes() {
    List<AlumniGroup.Hit> hits = AlumniGroup.parse(
      "+1 415 555 2671\n14155552671\n+2348031234567");
    assertEquals(2, hits.size());
    assertEquals("14155552671", hits.get(0).digits);
    assertEquals("2348031234567", hits.get(1).digits);
  }

  @Test
  public void matchUsesWorkingOrOriginalNumber() {
    Member ada = new Member();
    ada.kind = Member.KIND_ALUMNI;
    ada.phone = "2348090000000";
    ada.originalPhone = "2348031234567";
    assertTrue(AlumniGroup.sameNumber(ada, "2348031234567"));
    assertEquals(ada, AlumniGroup.match(Arrays.asList(ada), "2348031234567"));
  }

  @Test
  public void stubKeepsTheNumberAndOptionalName() {
    AlumniGroup.Hit hit = new AlumniGroup.Hit();
    hit.digits = "2348031234567";
    hit.name = "Chioma Bello";
    Member member = AlumniGroup.stub(hit);
    assertEquals(Member.KIND_ALUMNI, member.kind);
    assertTrue(member.inGroup);
    assertEquals("2348031234567", member.phone);
    assertEquals("2348031234567", member.originalPhone);
    assertEquals("Chioma Bello", member.name);
    assertEquals("Chioma", member.firstName);
    assertEquals("Bello", member.lastName);
    assertTrue(AlumniDesk.needsDetails(member));
    assertTrue(AlumniDesk.fillInQueue(member));
  }
}
