package com.example.markdowndesk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;

/** Bounded editor operations. Offsets always belong to the entire captured source. */
final class EditorSearch {
    static final int PAGE_SIZE = 100, HIGHLIGHT_LIMIT = 500;
    static final class Limited extends RuntimeException {
        Limited(String message) { super(message); }
    }
    static final class Result {
        final List<SearchEngine.Match> highlights = new ArrayList<>(), page = new ArrayList<>();
        int total;
        SearchEngine.Match next;
        Edit edit;
    }
    static final class Edit {
        final int start, end, count;
        final String text;
        Edit(int start, int end, String text, int count) {
            this.start=start; this.end=end; this.text=text; this.count=count;
        }
    }
    /** Cooperative limit: Android ICU copies input to String and cannot be interrupted inside find(). */
    static final class Budget {
        final BooleanSupplier cancelled;
        final long deadline = System.nanoTime() + 2_000_000_000L;
        long remaining;
        Budget(BooleanSupplier cancelled) { this(cancelled, 32_000_000L); }
        Budget(BooleanSupplier cancelled, long accesses) { this.cancelled=cancelled; remaining=accesses; }
        void check() {
            if (--remaining < 0 || cancelled.getAsBoolean() || Thread.currentThread().isInterrupted()
                    || ((remaining & 1023) == 0 && System.nanoTime() > deadline))
                throw new Limited("Search took too much work or was cancelled. Narrow the pattern and try again.");
        }
    }
    private static final class Input implements CharSequence {
        final String text; final int start,end; final Budget budget;
        Input(String text, int start, int end, Budget budget) { this.text=text;this.start=start;this.end=end;this.budget=budget; }
        public int length() { return end-start; }
        public char charAt(int index) { budget.check(); return text.charAt(start+index); }
        public CharSequence subSequence(int a,int b) { return new Input(text,start+a,start+b,budget); }
        public String toString() { budget.check(); return text.substring(start,end); }
    }
    private static Matcher matcher(String source,String query,SearchEngine.Options options,Budget budget) {
        budget.check();
        return SearchEngine.compile(query,options).matcher(new Input(source,0,source.length(),budget));
    }
    static Result scan(String source,String query,SearchEngine.Options options,int cursor,
                       int skipEmptyAt,int pageStart,Budget budget) {
        Result result=new Result();
        if(query.isEmpty())return result;
        Matcher matcher=matcher(source,query,options,budget);
        int line=1,offset=0;
        SearchEngine.Match first=null;
        while(find(matcher,budget)) {
            budget.check();
            while(offset<matcher.start()) { budget.check(); if(source.charAt(offset++)=='\n')line++; }
            boolean next=result.next==null && matcher.start()>=cursor
                    && !(matcher.start()==skipEmptyAt && matcher.end()==skipEmptyAt);
            boolean page=result.total>=pageStart && result.page.size()<PAGE_SIZE;
            if(first==null || next || page || result.total<HIGHLIGHT_LIMIT) {
                SearchEngine.Match match=new SearchEngine.Match(matcher.start(),matcher.end(),line);
                if(first==null)first=match;
                if(next)result.next=match;
                if(result.total<HIGHLIGHT_LIMIT)result.highlights.add(match);
                if(page)result.page.add(match);
            }
            result.total++;
        }
        if(result.next==null)result.next=first; // normal wrap, including a sole empty match
        return result;
    }
    static Result replaceOne(String source,String query,String replacement,SearchEngine.Options options,
                             int selectionStart,int selectionEnd,Budget budget) {
        Result result=new Result();
        if(query.isEmpty())return result;
        Matcher matcher=matcher(source,query,options,budget);
        int firstStart=-1;
        while(find(matcher,budget)) {
            budget.check();
            if(firstStart<0)firstStart=matcher.start();
            if((matcher.start()==selectionStart && matcher.end()==selectionEnd)
                    || matcher.start()>=Math.max(0,selectionEnd)) {
                result.edit=edit(matcher,replacement,options,budget);return result;
            }
        }
        if(firstStart>=0) {
            matcher.reset(); find(matcher,budget);
            result.edit=edit(matcher,replacement,options,budget);
        }
        return result;
    }
    private static Edit edit(Matcher matcher,String replacement,SearchEngine.Options options,Budget budget) {
        int start=matcher.start(),end=matcher.end();
        checkExpansion(matcher,replacement,options,0,budget);
        StringBuffer prefix=new StringBuffer();
        // appendReplacement expands captures from this original-source match, not a substring match.
        matcher.appendReplacement(prefix,options.regex?replacement:Matcher.quoteReplacement(replacement));
        return new Edit(start,end,prefix.substring(start),1);
    }
    static Result replaceAll(String source,String query,String replacement,SearchEngine.Options options,Budget budget) {
        Result result=new Result();
        if(query.isEmpty())return result;
        Matcher matcher=matcher(source,query,options,budget);
        StringBuffer output=new StringBuffer();
        int count=0;
        while(find(matcher,budget)) {
            budget.check();
            checkExpansion(matcher,replacement,options,output.length(),budget);
            matcher.appendReplacement(output,options.regex?replacement:Matcher.quoteReplacement(replacement));
            if(output.length()>16*1024*1024)throw new Limited("Replacement exceeds 16 million characters. Use a smaller replacement.");
            count++;
        }
        matcher.appendTail(output);
        if(output.length()>16*1024*1024)throw new Limited("Replacement exceeds 16 million characters. Use a smaller replacement.");
        if(count>0)result.edit=new Edit(0,source.length(),output.toString(),count);
        return result;
    }
    /** Bound expansion before Matcher can allocate a huge repeated capture replacement. */
    private static void checkExpansion(Matcher match,String replacement,SearchEngine.Options options,long used,Budget budget) {
        long size=0;
        for(int i=0;i<replacement.length();i++) {
            budget.check();
            char c=replacement.charAt(i);
            if(!options.regex){size++;}
            else if(c=='\\') {
                if(++i==replacement.length())throw new IllegalArgumentException("Trailing replacement escape");
                size++;
            } else if(c=='$') {
                if(++i==replacement.length())throw new IllegalArgumentException("Missing replacement group");
                int start,end;
                if(replacement.charAt(i)=='{') {
                    int close=i+1;
                    while(close<replacement.length() && replacement.charAt(close)!='}') {budget.check();close++;}
                    if(close==replacement.length())close=-1;
                    if(close<0)throw new IllegalArgumentException("Missing replacement group brace");
                    String name=replacement.substring(i+1,close);
                    start=match.start(name);end=match.end(name);i=close;
                } else {
                    char digit=replacement.charAt(i);
                    if(digit<'0'||digit>'9')throw new IllegalArgumentException("Invalid replacement group");
                    int group=digit-'0';
                    while(i+1<replacement.length()) {
                        budget.check();
                        digit=replacement.charAt(i+1);
                        if(digit<'0'||digit>'9')break;
                        long next=(long)group*10+digit-'0';
                        if(next>match.groupCount())break;
                        group=(int)next;i++;
                    }
                    start=match.start(group);end=match.end(group);
                }
                if(start>=0)size+=end-start;
            } else size++;
            if(size+used>16*1024*1024)throw new Limited("Replacement exceeds 16 million characters. Use a smaller replacement.");
        }
    }
    private static boolean find(Matcher matcher,Budget budget) {
        budget.check(); boolean found=matcher.find(); budget.check(); return found;
    }
    static String snippet(String source,int offset) {
        offset=Math.max(0,Math.min(offset,source.length()));
        int start=offset,end=offset;
        while(start>0 && offset-start<80 && source.charAt(start-1)!='\n')start--;
        while(end<source.length() && end-offset<80 && source.charAt(end)!='\n')end++;
        String line=source.substring(start,end).trim();
        return (start>0 && source.charAt(start-1)!='\n'?"…":"")+line
                +(end<source.length() && source.charAt(end)!='\n'?"…":"");
    }
}
