package com.example.markdowndesk;
import java.nio.file.*;
public final class EmitTableFixture {
  public static void main(String[] args) throws Exception {
    String md = "# Table check\n\n| A | B |\n| --- | --- |\n| 1 | 2 |\n\n| A very long heading in a wide table | Another long heading across the page | Third long heading |\n| --- | --- | --- |\n| wide content | more content | final column |\n";
    Files.writeString(Path.of(args[0]), MarkdownRenderer.render(md, UiTheme.palette(0,false),18));
  }
}
