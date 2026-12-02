package com.gathin.tvhome;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
public class MillosFixtureParserTest {
    private String row(String date,String time,String home,String away){return "<div class=\"dfMc-Module mc-notStarted\" data-title=\"colombia\" data-dia=\""+date+"\" data-hora=\""+time+"\"><img class=\"mc-teamLogo\" alt=\""+home+"\"><img class=\"mc-teamLogo\" alt=\""+away+"\">";}
    @Test public void convertsDeclaredProviderZoneAndSelectsNext(){
        String html="var originalGMT = -03;"+row("20261020","22:30","Millonarios","Once Caldas")+row("20261103","22:10","Millonarios","América de Cali");
        MillosFixtureParser.Fixture f=MillosFixtureParser.next(html,Instant.parse("2026-10-25T23:00:00Z"));
        assertNotNull(f);assertEquals("América de Cali",f.away);assertEquals(Instant.parse("2026-11-04T01:10:00Z"),f.kickoff);
    }
    @Test public void refusesUnspecifiedZoneAndWrongTeams(){assertNull(MillosFixtureParser.next(row("20261103","22:10","Millonarios","América"),Instant.EPOCH));assertNull(MillosFixtureParser.next("var originalGMT=-03;"+row("20261103","22:10","Otros","América"),Instant.EPOCH));}
    @Test public void doesNotShowFinishedOrMalformedDates(){assertNull(MillosFixtureParser.next("var originalGMT=-03;"+row("20269903","22:10","Millonarios","América"),Instant.EPOCH));}

    private String agenda(String code,String title,String phase){
        return "var originalGMT=-03;"+row("20261201","22:30","América de Cali","Millonarios")
                .replace("data-title=\"colombia\"", "data-title=\""+code+"\"")
                +"<span class=\"mc-titleFirst\">"+title+"</span><span class=\"mc-titleSecond\">"+phase+"</span>";
    }
    @Test public void namesCurrentLeagueSeasonAndQuadrangularPhase(){
        assertEquals("Cuadrangulares Liga BetPlay 2026-II",MillosFixtureParser.next(
                agenda("colombia","Colombia - Primera División II 2026","Grupo B - Fecha 4"),Instant.EPOCH).competition);
    }
    @Test public void doesNotKeepQuadrangularLabelWhenPhaseChanges(){
        assertEquals("Final Liga BetPlay 2026-II",MillosFixtureParser.next(
                agenda("colombia","Colombia - Primera División II 2026","Final - Vuelta"),Instant.EPOCH).competition);
    }
    @Test public void updatesSeasonAndOmitsUnspecifiedPhase(){
        assertEquals("Liga BetPlay 2027-I",MillosFixtureParser.next(
                agenda("colombia","Colombia - Primera División I 2027","Fecha 1"),Instant.EPOCH).competition);
    }
    @Test public void changesToCupRatherThanKeepingLeague(){
        assertEquals("Cuartos de final Copa Colombia 2027",MillosFixtureParser.next(
                agenda("colombia_copa","Colombia - Copa Colombia 2027","Cuartos de Final - Ida"),Instant.EPOCH).competition);
    }
    @Test public void unknownCompetitionIsNeverAssumedToBeCup(){
        assertEquals("Competición por confirmar",MillosFixtureParser.next(
                agenda("other","",""),Instant.EPOCH).competition);
    }
    @Test public void missingSeasonDoesNotInventAnEdition(){
        assertEquals("Liga BetPlay",MillosFixtureParser.next(
                agenda("colombia","","Grupo B - Fecha 4"),Instant.EPOCH).competition);
    }
    @Test public void preservesTheProviderHomeAndAwayTeamIds(){
        String html=agenda("colombia","Colombia - Primera División II 2026","Grupo B - Fecha 4")
                .replace("<img class=\"mc-teamLogo\" alt=\"América de Cali\">", "<div class=\"first mc-homeTeam mc-team\" data-id=\"66\"><img class=\"mc-teamLogo\" alt=\"América de Cali\"></div>")
                .replace("<img class=\"mc-teamLogo\" alt=\"Millonarios\">", "<div class=\"second mc-awayTeam mc-team\" data-id=\"184\"><img class=\"mc-teamLogo\" alt=\"Millonarios\"></div>");
        MillosFixtureParser.Fixture f=MillosFixtureParser.next(html,Instant.EPOCH);
        assertEquals("66",f.homeId); assertEquals("184",f.awayId);
        f=MillosFixtureParser.next(html.replace("mc-homeTeam","swap").replace("mc-awayTeam","mc-homeTeam").replace("swap","mc-awayTeam"),Instant.EPOCH);
        assertEquals("Millonarios",f.home); assertEquals("184",f.homeId);
        assertEquals("América de Cali",f.away); assertEquals("66",f.awayId);
    }
    @Test public void crestSourceAcceptsOnlyNumericTeamIds(){
        assertEquals("https://1287719000.rsc.cdn77.org/escudos/66.gif",MillosCrestSource.url("66"));
        for(String id:new String[]{null,"","0","../66","66?x=1","https://example.com","1234567"})assertNull(MillosCrestSource.url(id));
    }
}
