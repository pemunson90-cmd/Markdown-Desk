package com.example.markdowndesk.workspace.archive;
public final class ArchivePositionDump {
    public static void main(String[] args){
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }
        System.out.print("restore".equals(args[0])?ArchiveScrollScript.restorePosition(72,120,340):ArchiveScrollScript.position());
    }
}
