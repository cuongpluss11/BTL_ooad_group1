import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.font.FontRenderContext;
import java.awt.Rectangle;
import java.io.File;
import java.util.*;

import com.vp.plugin.*;
import com.vp.plugin.diagram.*;
import com.vp.plugin.diagram.shape.IClassUIModel;
import com.vp.plugin.model.*;
import com.vp.plugin.model.factory.IModelElementFactory;

/**
 * Dựng 10 sơ đồ UC 2.9 (Theo dõi báo cáo) trong Visual Paradigm. Tham số: thư mục xuất kết quả.
 * Một mô hình lớp dùng chung; mỗi VOPC chỉ hiện các thành viên của bước tương ứng.
 */
public class Ucd29Plugin implements VPPlugin, VPPluginCommandLineSupport {
    private final IModelElementFactory factory = IModelElementFactory.instance();
    private DiagramManager diagrams;
    private File out;

    private final Map<String, IClass> classes = new LinkedHashMap<>();
    private final Map<String, IPackage> packages = new HashMap<>();
    private final Map<String, Map<String, IAttribute>> attributes = new HashMap<>();
    private final Map<String, Map<String, IOperation>> operations = new HashMap<>();
    private final Map<String, String> texts = new HashMap<>();

    public void loaded(VPPluginInfo info) {}
    public void unloaded() {}

    public void invoke(String[] args) {
        try {
            out = new File(args[0]);
            ProjectManager projects = ApplicationManager.instance().getProjectManager();
            System.out.println("newProject=" + projects.newProject());
            diagrams = ApplicationManager.instance().getDiagramManager();
            defineClasses();
            sequence1a(); vopc1b();
            sequence2a(); vopc2b();
            sequence3a(); vopc3b();
            sequence4a(); vopc4b();
            sequence5a(); vopc5b();
            System.out.println("save=" + projects.saveProjectAs(new File(out, "UC2.9-Theo-doi-bao-cao.vpp")));
        } catch (Throwable error) {
            error.printStackTrace(System.out);
        }
    }

    private void export(IDiagramUIModel diagram, String figure) throws Exception {
        File file = new File(out, "png/Hinh_" + figure + ".png");
        file.getParentFile().mkdirs();
        ExportDiagramAsImageOption option = new ExportDiagramAsImageOption(ExportDiagramAsImageOption.IMAGE_TYPE_PNG);
        option.setScale(2f); // ảnh nét khi chèn vào tài liệu
        ApplicationManager.instance().getModelConvertionManager().exportDiagramAsImage(diagram, file, option);
        System.out.println("exported " + file.getName() + " " + file.length());
    }

    // =============================== MÔ HÌNH LỚP ===============================
    private void type(String packageName, String name, boolean isInterface) {
        IPackage owner = packages.computeIfAbsent(packageName, key -> {
            IPackage created = factory.createPackage();
            created.setName(key);
            return created;
        });
        IClass created = factory.createClass();
        created.setName(name);
        if (isInterface) created.addStereotype("Interface");
        owner.addChild(created);
        classes.put(name, created);
        attributes.put(name, new LinkedHashMap<>());
        operations.put(name, new LinkedHashMap<>());
    }

    private void attribute(String owner, String name, String typeName) {
        IAttribute attribute = classes.get(owner).createAttribute();
        attribute.setName(name);
        attribute.setType(typeName);
        attribute.setVisibility("private");
        attributes.get(owner).put(name, attribute);
        texts.put(owner + "." + name, "-" + name + " : " + typeName);
    }

    /** signature: "+ten(a:Kieu, b:Kieu):KieuTra"; key dùng để chọn thao tác hiển thị. */
    private void operation(String owner, String key, String signature) {
        IOperation operation = classes.get(owner).createOperation();
        int open = signature.indexOf('('), close = signature.lastIndexOf(')');
        operation.setName(signature.substring(1, open));
        operation.setVisibility(signature.startsWith("-") ? "private" : "public");
        String returns = signature.substring(close + 2);
        operation.setReturnType(returns);
        StringBuilder text = new StringBuilder(signature.substring(0, open + 1));
        String params = signature.substring(open + 1, close);
        if (!params.isEmpty()) {
            for (String pair : params.split(",")) {
                String[] parts = pair.trim().split(":");
                IParameter parameter = operation.createParameter();
                parameter.setName(parts[0]);
                parameter.setType(parts[1]);
                text.append(parts[0]).append(" : ").append(parts[1]).append(", ");
            }
            text.setLength(text.length() - 2);
        }
        text.append(") : ").append(returns);
        operations.get(owner).put(key, operation);
        texts.put(owner + "." + key, text.toString());
    }

    private static final String F = "ReportTrackingForm", C = "ProgressReportApiController",
        M = "ReportTrackingManager", D = "ResearchTopicDB", AD = "AdminDB", SF = "SecurityFilterChain",
        ST = "SessionTokenStore", IF = "IFileSecurityAndStorageSystem", IN = "INotificationSystem", IA = "IAuditLogSystem",
        EH = "ApiExceptionHandler", SR = "SecurityIntrusionRecorder", PR = "ProgressReport", RP = "ResearchPeriod",
        RT = "ResearchTopic";

    private void defineClasses() {
        String domain = "Business Services::Domain::ResearchTopic";
        String external = "Business Services::ExternalSystemInterfaces";
        String middleware = "Middleware::Security Framework";
        String persistence = "Business Services::Persistence";

        type("Presentation", F, false);
        operation(F, "viewTopicReports", "+viewTopicReports(topicId:String):void");
        operation(F, "displayReportList", "+displayReportList():void");
        operation(F, "downloadReportFile", "+downloadReportFile(reportId:String, fileId:String):void");
        operation(F, "saveFile", "+saveFile():void");
        operation(F, "submitProcessScore", "+submitProcessScore(reportId:String, score:float, comment:String):void");
        operation(F, "showEvaluationSaved", "+showEvaluationSaved():void");
        operation(F, "sendOverdueReminder", "+sendOverdueReminder(topicId:String):void");
        operation(F, "showReminderSent", "+showReminderSent():void");
        operation(F, "displayOutcome", "+displayOutcome():void");

        type(middleware, SF, false);
        operation(SF, "doFilterInternal",
            "+doFilterInternal(request:HttpServletRequest, response:HttpServletResponse, chain:FilterChain):void");
        type(middleware, ST, false);
        operation(ST, "validate", "+validate(token:String):SessionContext");
        type(middleware, SR, false);
        operation(SR, "record", "+record(request:HttpServletRequest, action:String, reason:String):void");

        type("Application::Web API", C, false);
        operation(C, "getTopicReports", "+getTopicReports(topicId:String):ResponseEntity<List<ProgressReportDTO>>");
        operation(C, "getReportFile", "+getReportFile(reportId:String, fileId:String):ResponseEntity<Resource>");
        operation(C, "putReportEvaluation",
            "+putReportEvaluation(reportId:String, dto:ProcessEvaluationDTO):ResponseEntity<ProgressReportDTO>");
        operation(C, "postOverdueReminder", "+postOverdueReminder(topicId:String):ResponseEntity<Void>");
        type("Application::Web API", EH, false);
        operation(EH, "status", "+status(error:ResponseStatusException, request:HttpServletRequest):ResponseEntity<ErrorDTO>");

        type("Application::Student & Lecturer Activities", M, false);
        operation(M, "list", "+getReportsBySupervisor(lecturerId:String, topicId:String):List<ProgressReport>");
        operation(M, "download", "+downloadReportFile(actorId:String, reportId:String, fileId:String):FileData");
        operation(M, "evaluate",
            "+evaluateProgressReport(lecturerId:String, reportId:String, score:float, comment:String):ProgressReport");
        operation(M, "remind", "+sendOverdueReminder(lecturerId:String, topicId:String):void");
        operation(M, "verifyReport", "-verifyLecturerSupervisesReport(lecturerId:String, reportId:String):void");
        operation(M, "verifyTopic", "-verifyLecturerSupervisesTopic(lecturerId:String, topic:ResearchTopic):void");
        operation(M, "verifyEvaluation", "-verifyEvaluationAllowed(topic:ResearchTopic, report:ProgressReport):void");
        operation(M, "verifyReminder",
            "-verifyReminderAllowed(period:ResearchPeriod, reports:List<ProgressReport>, recentReminders:int):void");

        type(persistence, D, false);
        operation(D, "findTopicById", "+findTopicById(topicId:String):ResearchTopic");
        operation(D, "findTopicByIdForUpdate", "+findTopicByIdForUpdate(topicId:String):ResearchTopic");
        operation(D, "findReportById", "+findReportById(reportId:String):ProgressReport");
        operation(D, "findReportsByTopic", "+findReportsByTopic(topicId:String):List<ProgressReport>");
        operation(D, "findPeriodById", "+findPeriodById(periodId:String):ResearchPeriod");
        operation(D, "findActiveMembers", "+findActiveMembers(topicId:String):List<Account>");
        operation(D, "saveProgressReport", "+saveProgressReport(report:ProgressReport):ProgressReport");
        type(persistence, AD, false);
        operation(AD, "getIntConfigValue", "+getIntConfigValue(key:String, defaultValue:int):int");
        operation(AD, "countRecentReminders", "+countRecentReminders(topicId:String, since:DateTime):int");

        type(domain, RP, false);
        attribute(RP, "periodId", "String");
        attribute(RP, "reportDeadline", "DateTime");
        type(domain, RT, false);
        attribute(RT, "topicId", "String");
        attribute(RT, "periodId", "String");
        attribute(RT, "supervisorId", "String");
        attribute(RT, "status", "TopicStatusEnum");
        type(domain, PR, false);
        attribute(PR, "reportId", "String");
        attribute(PR, "reportType", "ReportTypeEnum");
        attribute(PR, "submissionStatus", "ReportStatusEnum");
        attribute(PR, "attachmentFileId", "String");
        attribute(PR, "processScore", "float");
        attribute(PR, "lecturerComment", "String");
        operation(PR, "recordProcessEvaluation", "+recordProcessEvaluation(score:float, comment:String):void");

        type(external, IF, true);
        operation(IF, "retrieveAttachment", "+retrieveAttachment(fileId:String):FileData");
        type(external, IN, true);
        operation(IN, "broadcastNotification", "+broadcastNotification(recipients:List<Account>, notification:Notification):void");
        type(external, IA, true);
        operation(IA, "recordImmutableLog", "+recordImmutableLog(event:AuditEvent):AuditLog");
        operation(IA, "recordRejectedLog", "+recordRejectedLog(event:AuditEvent):void");
    }

    // ============================== BIỂU ĐỒ TUẦN TỰ ==============================
    private static final int FONT = 14, LINE = 17;
    private static final int ARROW_GAP = 7; // đầu mũi tên cao khoảng 10px, ô nhãn phải nằm trên nó
    private static final double PAGE_WIDTH = 468, PAGE_HEIGHT = 625; // vùng đặt hình trong trang (pt)
    private static final Font MEASURE = new Font("Arial", Font.PLAIN, FONT);

    /** Bề ngang một đoạn chữ ở cỡ FONT (px). */
    private static int textWidth(String text) {
        return (int) Math.ceil(MEASURE.getStringBounds(text, new FontRenderContext(null, true, true)).getWidth());
    }

    /** Đoạn dài hơn giới hạn này được ngắt tiếp tại chữ hoa. */
    private static int tokenLimit = 999;

    /** Các đoạn không được ngắt: tách tại dấu cách, trước "(" và sau "/". */
    private static List<String> tokens(String text) {
        List<String> result = new ArrayList<>();
        for (String word : text.split(" ")) {
            String[] parts = word.split("(?<=[^(])(?=\\((?!\\)))|(?<=/)(?=.)");
            for (int i = 0; i < parts.length; i++) {
                List<String> pieces = textWidth(parts[i]) > tokenLimit
                    ? nameRows(parts[i], tokenLimit) : Collections.singletonList(parts[i]);
                for (int j = 0; j < pieces.size(); j++) result.add((i == 0 && j == 0 ? " " : "") + pieces.get(j));
            }
        }
        return result;
    }

    private static List<String> wrap(String text, int limit) {
        List<String> rows = new ArrayList<>();
        String row = "";
        for (String token : tokens(text)) {
            String next = row.isEmpty() ? token.trim() : row + token;
            if (!row.isEmpty() && textWidth(next) > limit) {
                rows.add(row);
                row = token.trim();
            } else {
                row = next;
            }
        }
        rows.add(row);
        return rows;
    }

    /** Nhãn phải xuống dòng thì cả cụm trong ngoặc bắt đầu ở dòng dưới; cặp ngoặc rỗng "()" đi liền tên. */
    private static List<String> wrapLabel(String text, int limit) {
        int open = text.indexOf('(');
        while (open >= 0 && text.startsWith("()", open)) open = text.indexOf('(', open + 2);
        if (open <= 0 || textWidth(text) <= limit) return wrap(text, limit);
        List<String> rows = wrap(text.substring(0, open).trim(), limit);
        rows.addAll(wrap(text.substring(open), limit));
        return rows;
    }

    private static int widest(List<String> rows) {
        int result = 0;
        for (String row : rows) result = Math.max(result, textWidth(row));
        return result;
    }

    private static int longestToken(String text) {
        int result = 0;
        for (String token : tokens(text)) result = Math.max(result, textWidth(token.trim()));
        return result;
    }

    /** Ngắt tên lớp tại chữ hoa để hộp đường đời hẹp lại; tên trong mô hình giữ nguyên. */
    private static List<String> nameRows(String name, int limit) {
        List<String> rows = new ArrayList<>();
        String row = "";
        for (String part : name.split("(?<=[a-z])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])")) {
            if (part.equals("I") && row.isEmpty()) { row = part; continue; }
            if (!row.isEmpty() && !row.equals("I") && textWidth(row + part) > limit) {
                rows.add(row);
                row = part;
            } else {
                row += part;
            }
        }
        rows.add(row);
        return rows;
    }

    private static void transparent(IShapeUIModel shape) {
        shape.getFillColor().setTransparency(100);
        shape.getFillColor().applySetting();
    }

    private static void font(IDiagramElement element) {
        element.getElementFont().setValues("Arial", Font.PLAIN, FONT, Color.BLACK);
    }

    private static final class Line {
        String id, name;
        boolean isActor;
        int x, open = -1;
        IModelElement model;
        IDiagramElement shape;
        final List<int[]> spans = new ArrayList<>();
        final List<IActivation> activations = new ArrayList<>();
        final List<IDiagramElement> bars = new ArrayList<>();
        int at(int y) {
            for (int i = 0; i < spans.size(); i++) if (y >= spans.get(i)[0] && y <= spans.get(i)[1]) return i;
            return -1;
        }
        List<String> rows;
        int half() { return isActor ? 28 : (Math.max(widest(rows), textWidth(": " + rows.get(0))) + 18) / 2; }
    }

    private static final class Msg {
        Line from, to; String text, label, number; int y, rows = 1, slot, width; boolean isReturn; Object operand;
        String full() { return number.isEmpty() ? text : number + ": " + text; }
    }

    private static final class Note {
        Line at; String[] source; List<String> rows; int y;
    }

    private static final class Operand {
        String guard; int top, bottom; final List<Msg> messages = new ArrayList<>();
    }

    private static final class Fragment {
        int top, bottom, depth; Line first, last; final List<Operand> operands = new ArrayList<>();
    }

    private final class Seq {
        final Map<String, Line> lines = new LinkedHashMap<>();
        final List<Msg> messages = new ArrayList<>();
        final List<Note> notes = new ArrayList<>();
        final List<Fragment> fragments = new ArrayList<>();
        final Deque<Fragment> stack = new ArrayDeque<>();
        int y = 112, last = 112;

        Seq actor(String id) { return line(id, "Lecturer", true); }
        Seq object(String id, String className) { return line(id, className, false); }
        private Seq line(String id, String name, boolean isActor) {
            Line line = new Line();
            line.id = id; line.name = name; line.isActor = isActor;
            lines.put(id, line);
            return this;
        }

        private void add(String from, String to, String text, boolean isReturn) {
            Msg message = new Msg();
            message.from = lines.get(from); message.to = lines.get(to);
            message.text = text; message.isReturn = isReturn; message.y = y;
            messages.add(message);
            if (!stack.isEmpty()) {
                List<Operand> operands = stack.peek().operands;
                operands.get(operands.size() - 1).messages.add(message);
            }
            last = y;
        }
        void call(String from, String to, String text) {
            add(from, to, text, false);
            y += from.equals(to) ? 53 : 36;
            if (from.equals(to)) last += 18;
        }
        void ret(String from, String to, String text) { add(from, to, text, true); y += 36; }
        /** Lời gọi kèm trả về, bên nhận chỉ hoạt động trong khoảng đó. */
        void pair(String from, String to, String text, String result) {
            open(to); call(from, to, text); ret(to, from, result); close(to);
        }
        /** Mở thanh kích hoạt tại thông điệp kế tiếp. */
        void open(String id) { lines.get(id).open = y; }
        /** Đóng thanh kích hoạt tại thông điệp vừa vẽ. */
        void close(String id) {
            Line line = lines.get(id);
            line.spans.add(new int[] {line.open, last});
            line.open = -1;
        }
        void note(String at, String text) {
            Note note = new Note();
            note.at = lines.get(at); note.source = text.split("\n"); note.y = y - 14;
            notes.add(note);
            y += note.source.length * LINE + 31;
        }
        void alt(String guard, String first, String end) {
            Fragment fragment = new Fragment();
            fragment.top = y - 18; fragment.first = lines.get(first); fragment.last = lines.get(end);
            fragment.depth = stack.size();
            fragments.add(fragment);
            stack.push(fragment);
            operand(fragment, guard, fragment.top);
            y += 51;
        }
        void otherwise(String guard) {
            Fragment fragment = stack.peek();
            fragment.operands.get(fragment.operands.size() - 1).bottom = y - 18;
            operand(fragment, guard, y - 18);
            y += 45;
        }
        void end() {
            Fragment fragment = stack.pop();
            fragment.bottom = y - 22;
            fragment.operands.get(fragment.operands.size() - 1).bottom = fragment.bottom;
            y += 30;
        }
        private void operand(Fragment fragment, String guard, int top) {
            Operand operand = new Operand();
            operand.guard = guard; operand.top = top;
            fragment.operands.add(operand);
        }

        private static final int NOTE_PAD = 34, TAG = 31, NOTE_TEXT = 190; // dòng ghi chú ngắn hơn NOTE_TEXT giữ nguyên

        /** Bề ngang ô nhãn cho đoạn chữ rộng w: VP cắt chữ thành "..." nếu ô sát quá. */
        private int box(int w) { return w * 21 / 20 + 20; }

        /** Đặt đường đời sao cho mỗi nhãn, ghi chú và điều kiện khung nằm gọn giữa hai đường đời. */
        private void place(int target, int nameLimit) {
            List<Line> order = new ArrayList<>(lines.values());
            for (Line line : order) line.rows = nameRows(line.name, nameLimit);
            order.get(0).x = Math.max(30, lead(order.get(0)) + 4);
            for (int k = 1; k < order.size(); k++) {
                Line line = order.get(k), previous = order.get(k - 1);
                int x = previous.x + previous.half() + line.half() + 4;
                if (lead(line) > 0) x = Math.max(x, previous.x + lead(line) + 12);
                for (int number = 1; number <= messages.size(); number++) {
                    Msg message = messages.get(number - 1);
                    String text = message.full();
                    int need = box(Math.max(longestToken(text), Math.min(textWidth(text), target))) + 12;
                    int a = order.indexOf(message.from), b = order.indexOf(message.to);
                    if (a == b) {
                        if (a == k - 1) x = Math.max(x, previous.x + need + 16);
                    } else if (Math.max(a, b) == k) {
                        boolean fits = false;
                        for (int i = Math.min(a, b); i < k - 1; i++) if (order.get(i + 1).x - order.get(i).x >= need) fits = true;
                        if (!fits) x = Math.max(x, previous.x + need);
                    }
                }
                for (Note note : notes) {
                    if (note.at != previous) continue;
                    int longest = 0, full = 0;
                    for (String source : note.source) {
                        longest = Math.max(longest, longestToken(source));
                        full = Math.max(full, textWidth(source));
                    }
                    x = Math.max(x, previous.x + Math.max(longest, Math.min(full, Math.max(target, NOTE_TEXT))) + NOTE_PAD + 18);
                }
                for (Fragment fragment : fragments) {
                    if (fragment.first != previous || lead(fragment) != TAG) continue;
                    for (Operand operand : fragment.operands) x = Math.max(x, previous.x + textWidth("[" + operand.guard + "]") + 26);
                }
                line.x = x;
            }
            for (int number = 1; number <= messages.size(); number++) {
                Msg message = messages.get(number - 1);
                String text = message.full();
                int a = order.indexOf(message.from), b = order.indexOf(message.to);
                int span;
                if (a == b) {
                    message.slot = a;
                    span = room(message.from, box(Math.max(longestToken(text), Math.min(textWidth(text), target))) + 28) - 16;
                } else {
                    // khoảng trống đầu tiên tính từ bên gửi đủ cho nhãn một dòng; không có thì lấy khoảng rộng nhất
                    int step = b > a ? 1 : -1, chosen = -1, widestGap = -1;
                    for (int i = step > 0 ? a : a - 1; step > 0 ? i < b : i >= b; i += step) {
                        int gap = order.get(i + 1).x - order.get(i).x;
                        if (gap >= box(textWidth(text)) + 12) { chosen = i; widestGap = gap; break; }
                        if (gap > widestGap) { chosen = i; widestGap = gap; }
                    }
                    message.slot = chosen;
                    span = widestGap;
                }
                List<String> rows = wrapLabel(text, (span - 32) * 20 / 21);
                message.rows = rows.size();
                message.width = box(widest(rows));
                String joined = String.join("\n", rows);
                message.label = joined.substring(joined.indexOf(' ') + 1);
            }
            for (Note note : notes) {
                int full = 0;
                for (String source : note.source) full = Math.max(full, textWidth(source));
                int limit = room(note.at, Math.min(full, Math.max(target, NOTE_TEXT)) + NOTE_PAD + 18) - NOTE_PAD - 16;
                List<String> rows = new ArrayList<>();
                for (String source : note.source) rows.addAll(wrap(source, limit));
                note.rows = rows;
            }
        }

        /** Chỗ trống bên phải một đường đời; đường đời cuối cùng được dùng tuỳ ý tới last. */
        private int room(Line line, int last) {
            List<Line> order = new ArrayList<>(lines.values());
            int index = order.indexOf(line);
            return index < order.size() - 1 ? order.get(index + 1).x - line.x : Math.max(last, 150);
        }

        private boolean inside(Fragment inner, Fragment outer) {
            return inner != outer && inner.depth > outer.depth && inner.top >= outer.top && inner.bottom <= outer.bottom;
        }

        /**
         * Khoảng cách từ cạnh trái khung tới đường đời đầu tiên của nó. VP luôn vẽ điều kiện cách mép trái 38px:
         * khung đơn đặt sao cho thẻ tên nằm bên trái còn điều kiện nằm bên phải đường đời;
         * khung bọc khung khác phải lùi ra đủ xa để cả điều kiện nằm bên trái đường đời.
         */
        private int lead(Fragment fragment) {
            int inner = 0;
            for (Fragment other : fragments) {
                if (inside(other, fragment) && other.first == fragment.first) inner = Math.max(inner, lead(other));
            }
            if (inner == 0) return TAG;
            int guard = 0;
            for (Operand operand : fragment.operands) guard = Math.max(guard, textWidth("[" + operand.guard + "]"));
            return Math.max(guard + 52, inner + 16);
        }

        private int lead(Line line) {
            int result = 0;
            for (Fragment fragment : fragments) if (fragment.first == line) result = Math.max(result, lead(fragment));
            return result;
        }

        private int left(Fragment fragment) { return Math.max(2, fragment.first.x - lead(fragment)); }

        /** Cạnh phải khung: bao hết đường đời cuối, ghi chú, nhãn tự gọi và khung con. */
        private int right(Fragment fragment) {
            List<Line> order = new ArrayList<>(lines.values());
            int from = order.indexOf(fragment.first), to = order.indexOf(fragment.last);
            int result = fragment.last.x + fragment.last.half() + 4;
            for (Note note : notes) {
                int index = order.indexOf(note.at);
                if (note.y >= fragment.top && note.y <= fragment.bottom && index >= from && index <= to) {
                    result = Math.max(result, note.at.x + 8 + noteWidth(note) + 5);
                }
            }
            for (Msg message : messages) {
                int index = order.indexOf(message.from);
                if (message.from == message.to && message.y >= fragment.top && message.y <= fragment.bottom
                        && index >= from && index <= to) {
                    result = Math.max(result, message.from.x + 12 + message.width + 5);
                }
            }
            for (Fragment other : fragments) if (inside(other, fragment)) result = Math.max(result, right(other) + 10);
            return result;
        }

        /** Độ dãn thêm tại toạ độ gốc v do nhãn và ghi chú xuống dòng. */
        private int shift(int v) {
            int result = 0;
            for (Msg message : messages) if (message.y <= v) result += (message.rows - 1) * LINE;
            for (Note note : notes) if (note.y < v) result += (note.rows.size() - note.source.length) * LINE;
            return result;
        }

        private int noteWidth(Note note) { return widest(note.rows) + NOTE_PAD; }

        private int totalWidth() {
            int result = 0;
            for (Line line : lines.values()) result = Math.max(result, line.x + line.half());
            for (Note note : notes) result = Math.max(result, note.at.x + 10 + noteWidth(note));
            for (Fragment fragment : fragments) result = Math.max(result, right(fragment) + 4);
            return result + 4;
        }

        /** Số dòng đầu hộp cần thêm so với hai dòng mặc định. */
        private int head() {
            int rows = 1;
            for (Line line : lines.values()) if (!line.isActor) rows = Math.max(rows, line.rows.size() + 1);
            return Math.max(rows - 2, 0) * LINE;
        }

        private int totalHeight() { return y + shift(y) + head() + 10; }

        /**
         * Khung bọc một khung khác cùng bắt đầu ở một đường đời thì mở rộng sang đường đời liền trước:
         * điều kiện của nó nằm trong khoảng trống sẵn có, đỡ phải dãn thêm hình.
         */
        private void widenOuterFrames() {
            List<Line> order = new ArrayList<>(lines.values());
            List<Fragment> deepest = new ArrayList<>(fragments);
            deepest.sort((a, b) -> b.depth - a.depth);
            for (Fragment fragment : deepest) {
                while (lead(fragment) != TAG && order.indexOf(fragment.first) > 0) {
                    fragment.first = order.get(order.indexOf(fragment.first) - 1);
                }
            }
        }

        /**
         * Đánh số phân tầng: lời gọi mở một thanh kích hoạt có số n thì các lời gọi đi từ thanh đó
         * là n.1, n.2... Lời gọi của tác nhân là cấp ngoài cùng; thông điệp trả về không đánh số.
         */
        private void numberMessages() {
            // mỗi thanh kích hoạt nhớ các lời gọi đi vào nó: lời đầu tiên, và lời của từng nhánh alt khác
            Map<String, List<Msg>> callers = new HashMap<>();
            Map<String, Integer> count = new HashMap<>();
            for (Msg message : messages) {
                if (message.isReturn) { message.number = ""; continue; }
                int span = message.from.isActor ? -1 : message.from.at(message.y);
                String parent = "";
                if (span >= 0) {
                    for (Msg caller : callers.getOrDefault(message.from.id + "#" + span, Collections.emptyList())) {
                        Operand branch = branch(caller);
                        boolean first = parent.isEmpty();
                        if (first || branch != null && message.y >= branch.top && message.y <= branch.bottom) parent = caller.number;
                    }
                }
                int next = count.merge(parent, 1, Integer::sum);
                message.number = parent.isEmpty() ? String.valueOf(next) : parent + "." + next;
                if (message.from != message.to) {
                    int opened = message.to.at(message.y);
                    if (opened >= 0) callers.computeIfAbsent(message.to.id + "#" + opened, key -> new ArrayList<>()).add(message);
                }
            }
        }

        /** Nhánh alt trong cùng chứa thông điệp, null nếu nằm ngoài mọi khung. */
        private Operand branch(Msg message) {
            for (Fragment fragment : fragments) {
                for (Operand operand : fragment.operands) if (operand.messages.contains(message)) return operand;
            }
            return null;
        }

        /** Chọn cách xuống dòng cho cỡ chữ lớn nhất khi đặt vừa một trang. */
        private void arrange(String figure) {
            numberMessages();
            widenOuterFrames();
            int best = 70, bestName = 999;
            double bestSize = 0;
            int bestToken = 999;
            for (int limit : new int[] {999, 180, 140, 110}) for (int nameLimit : new int[] {999, 150, 120, 100, 80, 65}) {
                for (int target = 70; target <= 420; target += 10) {
                    tokenLimit = limit;
                    place(target, nameLimit);
                    double size = Math.min(PAGE_WIDTH / totalWidth(), PAGE_HEIGHT / (double) totalHeight()) * FONT;
                    if (size > bestSize * (limit == bestToken ? 1.005 : 1.06)) {
                        bestSize = size; best = target; bestName = nameLimit; bestToken = limit;
                    }
                }
            }
            tokenLimit = bestToken;
            place(best, bestName);
            System.out.println("size " + figure + " " + String.format("%.1f", bestSize) + "pt "
                + totalWidth() + "x" + totalHeight());
        }

        void build(String figure, String title) throws Exception {
            arrange(figure);
            // dời toạ độ theo số dòng thực tế
            int[] moved = new int[messages.size()];
            for (int i = 0; i < messages.size(); i++) moved[i] = messages.get(i).y + shift(messages.get(i).y);
            for (Line line : lines.values()) for (int[] span : line.spans) {
                span[0] += shift(span[0]); span[1] += shift(span[1]);
            }
            for (Fragment fragment : fragments) {
                fragment.top += shift(fragment.top); fragment.bottom += shift(fragment.bottom);
                for (Operand operand : fragment.operands) {
                    operand.top += shift(operand.top); operand.bottom += shift(operand.bottom);
                }
            }
            int[] noteY = new int[notes.size()];
            for (int i = 0; i < notes.size(); i++) noteY[i] = notes.get(i).y + shift(notes.get(i).y);
            int down = head();
            int height = y + shift(y) + down - 24;
            for (int i = 0; i < notes.size(); i++) notes.get(i).y = noteY[i];
            for (int i = 0; i < messages.size(); i++) messages.get(i).y = moved[i] + down;
            for (Line line : lines.values()) for (int[] span : line.spans) { span[0] += down; span[1] += down; }
            for (Note note : notes) note.y += down;
            for (Fragment fragment : fragments) {
                fragment.top += down; fragment.bottom += down;
                for (Operand operand : fragment.operands) { operand.top += down; operand.bottom += down; }
            }

            IInteractionDiagramUIModel diagram = (IInteractionDiagramUIModel)
                diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_INTERACTION_DIAGRAM);
            diagram.setName("Hinh " + figure.replace('_', '.') + " - " + title);
            diagram.setShowSequenceNumbers(true);
            diagram.setShowActivations(true);

            // khung alt vẽ trước để nằm dưới các thanh kích hoạt và thông điệp
            List<IShapeUIModel> frames = new ArrayList<>();
            Map<Fragment, ICombinedFragment> combinedModels = new LinkedHashMap<>();
            Map<Operand, IInteractionOperand> operandModels = new HashMap<>();
            for (Fragment fragment : fragments) {
                ICombinedFragment combined = factory.createCombinedFragment();
                combined.setInteractionOperator("alt");
                combinedModels.put(fragment, combined);
                int left = left(fragment);
                int right = right(fragment);
                IShapeUIModel frame = (IShapeUIModel) diagrams.createDiagramElement(diagram, combined);
                frame.setBounds(left, fragment.top, right - left, fragment.bottom - fragment.top);
                font(frame);
                transparent(frame); // không che đường đời
                frames.add(frame);
                for (Operand operand : fragment.operands) {
                    IInteractionOperand model = combined.createInteractionOperand();
                    IInteractionConstraint guard = factory.createInteractionConstraint();
                    guard.setConstraint(operand.guard);
                    model.setGuard(guard);
                    operandModels.put(operand, model);
                    IShapeUIModel shape = (IShapeUIModel) diagrams.createDiagramElement(diagram, model);
                    int index = fragment.operands.indexOf(operand);
                    int top = index == 0 ? operand.top : operand.top - 20;
                    int bottom = index == fragment.operands.size() - 1 ? operand.bottom : operand.bottom - 20;
                    shape.setBounds(left, top, right - left, bottom - top);
                    font(shape);
                    transparent(shape);
                    frames.add(shape);
                    frame.addChild(shape);
                }
            }

            for (Line line : lines.values()) {
                if (line.isActor) {
                    IInteractionActor actor = factory.createInteractionActor();
                    actor.setName(line.name);
                    line.model = actor;
                    line.shape = diagrams.createDiagramElement(diagram, actor);
                } else {
                    IInteractionLifeLine lifeLine = factory.createInteractionLifeLine();
                    lifeLine.setName("");
                    classes.get(line.name).setName(String.join("\n", line.rows));
                    lifeLine.setBaseClassifier(classes.get(line.name));
                    line.model = lifeLine;
                    line.shape = diagrams.createDiagramElement(diagram, lifeLine);
                }
                line.shape.setBounds(line.x - line.half(), 20, line.half() * 2, height);
                font(line.shape);
                for (int[] span : line.spans) {
                    if (line.isActor) continue;
                    IActivation activation = factory.createActivation();
                    ((IInteractionLifeLine) line.model).addActivation(activation);
                    IDiagramElement bar = diagrams.createDiagramElement(diagram, activation);
                    bar.setBounds(line.x - 5, span[0], 10, Math.max(span[1] - span[0], 16));
                    line.activations.add(activation);
                    line.bars.add(bar);
                }
                if (line.isActor) line.spans.clear();
            }

            // đường đời nằm trong khung phải được khai báo là "được bao phủ", nếu không VP che mất nét đứt
            for (Map.Entry<Fragment, ICombinedFragment> entry : combinedModels.entrySet()) {
                for (Line line : lines.values()) {
                    if (line.x > left(entry.getKey()) && line.x < right(entry.getKey())) entry.getValue().addCoveredLifeLine(line.model);
                }
            }

            Map<Msg, IMessage> models = new HashMap<>();
            for (int number = 1; number <= messages.size(); number++) {
                models.put(messages.get(number - 1), draw(diagram, number, messages.get(number - 1)));
            }
            for (Map.Entry<Operand, IInteractionOperand> entry : operandModels.entrySet()) {
                for (Msg message : entry.getKey().messages) entry.getValue().addMessage(models.get(message));
            }

            for (Note note : notes) {
                INOTE model = factory.createNOTE();
                model.setName("");
                model.setDescription(String.join("\n", note.rows));
                IShapeUIModel shape = (IShapeUIModel) diagrams.createDiagramElement(diagram, model);
                shape.setBounds(note.at.x + 8, note.y, noteWidth(note), note.rows.size() * LINE + 8);
                shape.resetCaption();
                font(shape);
            }
            for (int i = frames.size() - 1; i >= 0; i--) frames.get(i).sendToBack();
            export(diagram, figure);
            for (Line line : lines.values()) if (!line.isActor) classes.get(line.name).setName(line.name);
        }

        private IMessage draw(IDiagramUIModel diagram, int number, Msg row) {
            IMessage message = factory.createMessage();
            message.setName(row.label);
            message.setSequenceNumber(row.number.isEmpty() ? null : row.number);
            message.setActionType(row.isReturn ? factory.createActionTypeReturn() : factory.createActionTypeCall());
            message.setFrom(row.from.model);
            message.setTo(row.to.model);
            int source = row.from.at(row.y), target = row.to.at(row.y);
            if (source >= 0) message.setFromActivation(row.from.activations.get(source));
            if (target >= 0) message.setToActivation(row.to.activations.get(target));
            IDiagramElement from = source >= 0 ? row.from.bars.get(source) : row.from.shape;
            IDiagramElement to = target >= 0 ? row.to.bars.get(target) : row.to.shape;
            Point[] points;
            if (row.from == row.to) {
                int x = row.from.x + 5;
                points = new Point[] {new Point(x, row.y), new Point(x + 24, row.y),
                    new Point(x + 24, row.y + 18), new Point(x, row.y + 18)};
            } else {
                int direction = row.to.x > row.from.x ? 1 : -1;
                points = new Point[] {new Point(row.from.x + (source >= 0 ? 5 * direction : 0), row.y),
                    new Point(row.to.x - (target >= 0 ? 5 * direction : 0), row.y)};
            }
            IDiagramElement arrow = diagrams.createConnector(diagram, message, from, to, points);
            font(arrow);
            arrow.resetCaption();
            List<Line> order = new ArrayList<>(lines.values());
            int labelHeight = row.rows * LINE + 6;
            int labelLeft = row.from == row.to ? row.from.x + 10
                : (order.get(row.slot).x + order.get(row.slot + 1).x - row.width) / 2;
            arrow.getCaptionUIModel().setBounds(labelLeft, row.y - labelHeight - ARROW_GAP, row.width, labelHeight);
            arrow.setRequestResetCaption(false);
            return message;
        }
    }

private static final String FORM = "Form", SEC = "Sec", TOKEN = "Token", API = "Api", MGR = "Mgr", DB = "DB",
        ADMIN = "Admin", FILE = "File", REP = "Rep", NOTIF = "Notif", AUDIT = "Audit", EXH = "Exh",
        RECORDER = "Recorder", S = "S";

    private Seq seq(String... ids) {
        Map<String, String> names = new HashMap<>(Map.of(FORM, F, SEC, SF, TOKEN, ST, API, C, MGR, M,
            DB, D, FILE, IF, REP, PR, NOTIF, IN, AUDIT, IA));
        names.put(ADMIN, AD);
        names.put(EXH, EH);
        names.put(RECORDER, SR);
        Seq seq = new Seq();
        seq.actor(S);
        for (String id : ids) seq.object(id, names.get(id));
        return seq;
    }

    private static final String LIST = "getReportsBySupervisor(lecturerId, topicId)";
    private static final String DOWNLOAD = "downloadReportFile(lecturerId, reportId, fileId)";
    private static final String EVALUATE = "evaluateProgressReport(lecturerId, reportId, score, comment)";
    private static final String REMIND = "sendOverdueReminder(lecturerId, topicId)";
    private static final String RETRIEVE = "retrieveAttachment(fileId)";
    private static final String RECORD = "recordProcessEvaluation(score, comment)";
    private static final String SCORE_LOG = "recordImmutableLog(processScoreEvent)";
    private static final String SCORE_NOTIFY = "broadcastNotification(groupMembers, processGradeNotif)";
    private static final String REMIND_NOTIFY = "broadcastNotification(groupMembers, overdueReminderNotif)";
    private static final String REMIND_LOG = "recordImmutableLog(reminderEvent)";

    private void sequence1a() throws Exception {
        Seq s = seq(FORM, MGR, FILE, REP, NOTIF, AUDIT);
        s.open(FORM); s.call(S, FORM, "viewTopicReports(topicId)");
        s.pair(FORM, MGR, LIST, "progressReports");
        s.ret(FORM, S, "displayReportList()"); s.close(FORM);
        s.y += 5;
        s.alt("tải tệp báo cáo", S, AUDIT);
        s.y += 6;
        s.open(FORM); s.call(S, FORM, "downloadReportFile(reportId, fileId)");
        s.open(MGR); s.call(FORM, MGR, DOWNLOAD);
        s.pair(MGR, FILE, RETRIEVE, "fileData");
        s.ret(MGR, FORM, "fileData"); s.close(MGR);
        s.ret(FORM, S, "saveFile()"); s.close(FORM);
        s.otherwise("chấm điểm quá trình");
        s.open(FORM); s.call(S, FORM, "submitProcessScore(reportId, score, comment)");
        s.open(MGR); s.call(FORM, MGR, EVALUATE);
        s.pair(MGR, REP, RECORD, "void");
        s.pair(MGR, AUDIT, SCORE_LOG, "auditLog");
        s.pair(MGR, NOTIF, SCORE_NOTIFY, "void");
        s.ret(MGR, FORM, "evaluatedReport"); s.close(MGR);
        s.ret(FORM, S, "showEvaluationSaved()"); s.close(FORM);
        s.otherwise("nhắc nộp báo cáo quá hạn");
        s.open(FORM); s.call(S, FORM, "sendOverdueReminder(topicId)");
        s.open(MGR); s.call(FORM, MGR, REMIND);
        s.pair(MGR, NOTIF, REMIND_NOTIFY, "void");
        s.pair(MGR, AUDIT, REMIND_LOG, "auditLog");
        s.ret(MGR, FORM, "void"); s.close(MGR);
        s.ret(FORM, S, "showReminderSent()"); s.close(FORM);
        s.end();
        s.build("2_9_1a", "Sequence UC 2.9 (Giao dien he thong con)");
    }

    private void sequence2a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, MGR, FILE, EXH, RECORDER, AUDIT);
        s.open(FORM); s.call(S, FORM, "downloadReportFile(reportId, fileId)");
        s.open(SEC); s.call(FORM, SEC, "doFilterInternal(request, response, chain)");
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(lecturerId, LECTURER)");
        s.open(MGR); s.call(SEC, MGR, DOWNLOAD);
        s.call(MGR, MGR, "verifyLecturerSupervisesReport(lecturerId, reportId)");
        s.y += 5;
        s.alt("không hướng dẫn đề tài của báo cáo", SEC, AUDIT);
        s.y += 6;
        s.ret(MGR, SEC, "<<exception>> ResponseStatusException(403)");
        s.open(EXH); s.call(SEC, EXH, "status(error, request)");
        s.open(RECORDER); s.call(EXH, RECORDER, "record(request, OBJECT_ACCESS_DENIED, reason)");
        s.open(AUDIT); s.call(RECORDER, AUDIT, "recordRejectedLog(rejectedEvent)");
        s.note(AUDIT, "REQUIRES_NEW");
        s.ret(AUDIT, RECORDER, "void"); s.close(AUDIT);
        s.ret(RECORDER, EXH, "void"); s.close(RECORDER);
        s.ret(EXH, SEC, "HTTP 403 Forbidden"); s.close(EXH);
        s.otherwise("là giảng viên hướng dẫn");
        s.note(MGR, "fileId phải trùng report.attachmentFileId\nsai thì 404");
        s.y += 4;
        s.open(FILE); s.call(MGR, FILE, RETRIEVE);
        s.y += 4;
        s.alt("tệp còn và đã quét sạch", SEC, FILE);
        s.ret(FILE, MGR, "fileData");
        s.ret(MGR, SEC, "fileData");
        s.otherwise("tệp mất hoặc chưa sạch");
        s.ret(FILE, MGR, "<<exception>> AttachmentUnavailableException"); s.close(FILE);
        s.ret(MGR, SEC, "error404NotFound"); s.close(MGR);
        s.end();
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.build("2_9_2a", "Sequence UC 2.9 (Bao mat)");
    }

    /** Phần lưu trữ của hai luồng ghi, dùng chung cho 3a và 5a. */
    private void evaluation(Seq s) {
        s.pair(MGR, DB, "findReportById(reportId)", "report");
        s.pair(MGR, DB, "findTopicByIdForUpdate(report.topicId)", "topic");
        s.call(MGR, MGR, "verifyLecturerSupervisesTopic(lecturerId, topic)");
        s.call(MGR, MGR, "verifyEvaluationAllowed(topic, report)");
        s.note(MGR, "đề tài IN_PROGRESS / UNDER_EVALUATION và\nbáo cáo đã nộp, sai thì 409; điểm 0..10 và\nnhận xét bắt buộc, sai thì 400");
        s.y += 3;
        s.pair(MGR, REP, RECORD, "void");
        s.pair(MGR, DB, "saveProgressReport(report)", "savedReport");
        s.pair(MGR, AUDIT, SCORE_LOG, "auditLog");
        s.note(MGR, "nhật ký giữ điểm cũ và điểm mới");
        s.y += 3;
        s.pair(MGR, DB, "findActiveMembers(topic.topicId)", "groupMembers");
        s.pair(MGR, NOTIF, SCORE_NOTIFY, "void");
    }

    private void reminder(Seq s) {
        s.pair(MGR, DB, "findTopicByIdForUpdate(topicId)", "topic");
        s.call(MGR, MGR, "verifyLecturerSupervisesTopic(lecturerId, topic)");
        s.pair(MGR, DB, "findPeriodById(topic.periodId)", "period");
        s.pair(MGR, DB, "findReportsByTopic(topicId)", "reports");
        s.pair(MGR, ADMIN, "getIntConfigValue(report_reminder_cooldown_hours, 24)", "cooldownHours");
        s.pair(MGR, ADMIN, "countRecentReminders(topicId, serverNow - cooldownHours)", "recentReminders");
        s.call(MGR, MGR, "verifyReminderAllowed(period, reports, recentReminders)");
        s.note(MGR, "đã quá reportDeadline, chưa nộp báo cáo định kỳ\nvà chưa nhắc trong cooldown, sai thì 409");
        s.y += 3;
        s.pair(MGR, DB, "findActiveMembers(topicId)", "groupMembers");
        s.pair(MGR, NOTIF, REMIND_NOTIFY, "void");
        s.pair(MGR, AUDIT, REMIND_LOG, "auditLog");
    }

    private void sequence3a() throws Exception {
        Seq s = seq(FORM, MGR, DB, ADMIN, REP, NOTIF, AUDIT);
        s.alt("chấm điểm quá trình", S, AUDIT);
        s.y += 6;
        s.open(FORM); s.call(S, FORM, "submitProcessScore(reportId, score, comment)");
        s.open(MGR); s.call(FORM, MGR, EVALUATE);
        s.note(MGR, "@Transactional (REQUIRED)");
        evaluation(s);
        s.ret(MGR, FORM, "savedReport"); s.close(MGR);
        s.ret(FORM, S, "showEvaluationSaved()"); s.close(FORM);
        s.otherwise("nhắc nộp báo cáo quá hạn");
        s.open(FORM); s.call(S, FORM, "sendOverdueReminder(topicId)");
        s.open(MGR); s.call(FORM, MGR, REMIND);
        s.note(MGR, "@Transactional (REQUIRED)");
        reminder(s);
        s.ret(MGR, FORM, "void"); s.close(MGR);
        s.ret(FORM, S, "showReminderSent()"); s.close(FORM);
        s.end();
        s.build("2_9_3a", "Sequence UC 2.9 (Persistence va Transaction)");
    }

    private void sequence4a() throws Exception {
        Seq s = seq(FORM, API, MGR);
        s.open(FORM); s.call(S, FORM, "viewTopicReports(topicId)");
        s.open(API); s.call(FORM, API, "GET /api/topics/{topicId}/reports (Cookie)");
        s.pair(API, MGR, LIST, "progressReports");
        s.ret(API, FORM, "HTTP 200 OK (List<ProgressReportDTO>)"); s.close(API);
        s.ret(FORM, S, "displayReportList()"); s.close(FORM);
        s.open(FORM); s.call(S, FORM, "downloadReportFile(reportId, fileId)");
        s.open(API); s.call(FORM, API, "GET /api/reports/{reportId}/files/{fileId} (Cookie)");
        s.pair(API, MGR, DOWNLOAD, "fileData");
        s.ret(API, FORM, "HTTP 200 OK (tệp đính kèm)"); s.close(API);
        s.ret(FORM, S, "saveFile()"); s.close(FORM);
        s.open(FORM); s.call(S, FORM, "submitProcessScore(reportId, score, comment)");
        s.open(API); s.call(FORM, API, "PUT /api/reports/{reportId}/evaluation (ProcessEvaluationDTO + Cookie + CSRF)");
        s.pair(API, MGR, "evaluateProgressReport(lecturerId, reportId, dto.score, dto.comment)", "evaluatedReport");
        s.ret(API, FORM, "HTTP 200 OK (ProgressReportDTO)"); s.close(API);
        s.ret(FORM, S, "showEvaluationSaved()"); s.close(FORM);
        s.open(FORM); s.call(S, FORM, "sendOverdueReminder(topicId)");
        s.open(API); s.call(FORM, API, "POST /api/topics/{topicId}/reports/remind (Cookie + CSRF)");
        s.pair(API, MGR, REMIND, "void");
        s.ret(API, FORM, "HTTP 204 No Content"); s.close(API);
        s.ret(FORM, S, "showReminderSent()"); s.close(FORM);
        s.build("2_9_4a", "Sequence UC 2.9 (Phan tan Web API)");
    }

    /** Mẫu yêu cầu được bảo vệ: gửi HTTP, xác thực phiên, chuyển tới controller. */
    private void request(Seq s, String http, String handler) {
        s.open(SEC); s.call(FORM, SEC, http);
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(lecturerId, LECTURER)");
        s.open(API); s.call(SEC, API, handler);
    }

    private void respond(Seq s, String http) {
        s.ret(API, SEC, http); s.close(API);
        s.ret(SEC, FORM, "response"); s.close(SEC);
    }

    private void sequence5a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, API, MGR, DB, ADMIN, FILE, REP, NOTIF, EXH, RECORDER, AUDIT);
        s.alt("xem danh sách báo cáo", S, AUDIT);
        s.y += 6;
        s.open(FORM); s.call(S, FORM, "viewTopicReports(topicId)");
        request(s, "GET /api/topics/{topicId}/reports (Cookie)", "getTopicReports(topicId)");
        s.open(MGR); s.call(API, MGR, LIST);
        s.pair(MGR, DB, "findTopicById(topicId)", "topic");
        s.call(MGR, MGR, "verifyLecturerSupervisesTopic(lecturerId, topic)");
        s.pair(MGR, DB, "findReportsByTopic(topicId)", "progressReports");
        s.ret(MGR, API, "progressReports"); s.close(MGR);
        respond(s, "HTTP 200 OK (List<ProgressReportDTO>)");
        s.ret(FORM, S, "displayReportList()"); s.close(FORM);

        s.otherwise("tải tệp báo cáo");
        s.open(FORM); s.call(S, FORM, "downloadReportFile(reportId, fileId)");
        request(s, "GET /api/reports/{reportId}/files/{fileId} (Cookie)", "getReportFile(reportId, fileId)");
        s.open(MGR); s.call(API, MGR, DOWNLOAD);
        s.call(MGR, MGR, "verifyLecturerSupervisesReport(lecturerId, reportId)");
        s.pair(MGR, DB, "findReportById(reportId)", "report");
        s.pair(MGR, DB, "findTopicById(report.topicId)", "topic");
        s.y += 5;
        s.alt("không hướng dẫn đề tài của báo cáo", SEC, AUDIT);
        s.ret(MGR, API, "<<exception>> ResponseStatusException(403)");
        s.open(EXH); s.call(API, EXH, "status(error, request)");
        s.open(RECORDER); s.call(EXH, RECORDER, "record(request, OBJECT_ACCESS_DENIED, reason)");
        s.open(AUDIT); s.call(RECORDER, AUDIT, "recordRejectedLog(rejectedEvent)");
        s.note(AUDIT, "REQUIRES_NEW");
        s.ret(AUDIT, RECORDER, "void"); s.close(AUDIT);
        s.ret(RECORDER, EXH, "void"); s.close(RECORDER);
        s.ret(EXH, SEC, "HTTP 403 Forbidden"); s.close(EXH);
        s.otherwise("là giảng viên hướng dẫn");
        s.note(MGR, "fileId phải trùng report.attachmentFileId\nsai thì 404");
        s.y += 4;
        s.pair(MGR, FILE, RETRIEVE, "fileData");
        s.note(MGR, "tệp mất hoặc chưa sạch: 404");
        s.y += 3;
        s.ret(MGR, API, "fileData"); s.close(MGR);
        s.ret(API, SEC, "HTTP 200 OK (tệp đính kèm)"); s.close(API);
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.y += 5;
        s.alt("HTTP 200", S, FORM);
        s.y += 6;
        s.ret(FORM, S, "saveFile()");
        s.otherwise("403 hoặc 404");
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.end();

        s.otherwise("chấm điểm quá trình");
        s.open(FORM); s.call(S, FORM, "submitProcessScore(reportId, score, comment)");
        request(s, "PUT /api/reports/{reportId}/evaluation (ProcessEvaluationDTO + Cookie + CSRF)",
            "putReportEvaluation(reportId, dto)");
        s.open(MGR); s.call(API, MGR, "evaluateProgressReport(lecturerId, reportId, dto.score, dto.comment)");
        s.note(MGR, "@Transactional (REQUIRED)\nsai quyền: 403 như nhánh tải tệp");
        s.y += 3;
        evaluation(s);
        s.ret(MGR, API, "savedReport"); s.close(MGR);
        respond(s, "HTTP 200 OK (ProgressReportDTO)");
        s.ret(FORM, S, "showEvaluationSaved()"); s.close(FORM);

        s.otherwise("nhắc nộp báo cáo quá hạn");
        s.open(FORM); s.call(S, FORM, "sendOverdueReminder(topicId)");
        request(s, "POST /api/topics/{topicId}/reports/remind (Cookie + CSRF)", "postOverdueReminder(topicId)");
        s.open(MGR); s.call(API, MGR, REMIND);
        s.note(MGR, "@Transactional (REQUIRED)\nsai quyền: 403 như nhánh tải tệp");
        s.y += 3;
        reminder(s);
        s.ret(MGR, API, "void"); s.close(MGR);
        respond(s, "HTTP 204 No Content");
        s.ret(FORM, S, "showReminderSent()"); s.close(FORM);
        s.end();
        s.build("2_9_5a", "Sequence UC 2.9 (Thiet ke cuoi cung)");
    }

    // ============================== BIỂU ĐỒ LỚP VOPC ==============================
    /** Mỗi dòng là một hàng của lưới; "." là ô trống. */
    private static final Map<String, String[]> GRID = Map.of(
        "2_9_1b", new String[] {"ReportTrackingForm .", "ReportTrackingManager IFileSecurityAndStorageSystem", "ProgressReport INotificationSystem", ". IAuditLogSystem"},
        "2_9_2b", new String[] {"ReportTrackingForm .", "ReportTrackingManager IFileSecurityAndStorageSystem", "SecurityFilterChain ApiExceptionHandler", "SessionTokenStore SecurityIntrusionRecorder", ". IAuditLogSystem"},
        "2_9_3b", new String[] {"ReportTrackingForm . .", "ReportTrackingManager AdminDB INotificationSystem", "ResearchTopicDB ProgressReport IAuditLogSystem", "ResearchPeriod ResearchTopic ."},
        "2_9_4b", new String[] {"ReportTrackingForm", "ProgressReportApiController", "ReportTrackingManager"},
        "2_9_5b", new String[] {"SessionTokenStore SecurityFilterChain ReportTrackingForm", "AdminDB ProgressReportApiController ApiExceptionHandler", "IFileSecurityAndStorageSystem ReportTrackingManager SecurityIntrusionRecorder", "INotificationSystem ResearchTopicDB IAuditLogSystem", "ResearchPeriod ResearchTopic ProgressReport"});

    private static final class Box {
        String name;
        final List<String> attributeTexts = new ArrayList<>(), operationTexts = new ArrayList<>();
        final List<IAttribute> hiddenAttributes = new ArrayList<>();
        final List<IOperation> hiddenOperations = new ArrayList<>();
        int width, height, x, y;

        /** Bề ngang theo giới hạn dòng, nhưng không cắt ngang một từ. */
        void size(int limit, boolean isInterface) {
            int natural = textWidth(name) * 11 / 10 + 22, minimum = natural;
            List<String> members = new ArrayList<>(attributeTexts);
            members.addAll(operationTexts);
            for (String member : members) {
                natural = Math.max(natural, textWidth(member) + 16);
                for (String word : member.split(" ")) minimum = Math.max(minimum, textWidth(word) + 16);
            }
            width = Math.max(minimum, Math.min(limit, natural));
            height = 22 + (isInterface ? LINE : 0) + compartment(attributeTexts) + compartment(operationTexts) + 2;
        }

        private int compartment(List<String> members) {
            int rows = 0;
            for (String member : members) rows += wrap(member, width - 12).size();
            return Math.max(rows * LINE + 4, 14);
        }
    }

    private static final class Edge {
        String from, to, label;
        IModelElement model;
        List<Point> path;
    }

    private final class Vopc {
        final IClassDiagramUIModel diagram;
        final String figure;
        final Map<String, Box> boxes = new LinkedHashMap<>();
        final List<Edge> edges = new ArrayList<>();
        private static final int GAP_X = 48, GAP_Y = 44;
        private static final int STEP = 6, CLEAR = 2; // ô lưới định tuyến và khoảng cách tối thiểu tới hộp (số ô)

        Vopc(String figure, String title) {
            this.figure = figure;
            diagram = (IClassDiagramUIModel) diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_CLASS_DIAGRAM);
            diagram.setName("Hinh " + figure.replace('_', '.') + " - " + title);
            diagram.setShowClassEmptyCompartments(IClassDiagramUIModel.SHOW_CLASS_EMPTY_COMPARTMENTS_YES);
        }

        /** members là các khóa thành viên được hiện; vị trí lấy từ GRID. */
        void box(String name, int centre, int top, String... members) {
            Set<String> shown = new HashSet<>(Arrays.asList(members));
            Box box = new Box();
            box.name = name;
            for (Map.Entry<String, IAttribute> entry : attributes.get(name).entrySet()) {
                if (shown.contains(entry.getKey())) box.attributeTexts.add(texts.get(name + "." + entry.getKey()));
                else box.hiddenAttributes.add(entry.getValue());
            }
            for (Map.Entry<String, IOperation> entry : operations.get(name).entrySet()) {
                if (shown.contains(entry.getKey())) box.operationTexts.add(texts.get(name + "." + entry.getKey()));
                else box.hiddenOperations.add(entry.getValue());
            }
            boxes.put(name, box);
        }

        // Toạ độ cũ của đường nối không còn dùng; đường được định tuyến sau khi xếp lưới.
        Rectangle of(String name) { return new Rectangle(0, 0, 10, 10); }
        int middle(String name) { return 0; }
        int right(String name) { return 0; }
        int bottom(String name) { return 0; }
        Point[] down(String from, String to, int x) { return new Point[0]; }
        Point[] elbow(String from, String to, int x) { return new Point[0]; }

        void association(String from, String to, String fromMultiplicity, String toMultiplicity, boolean directed,
                         String name, Point... ignored) {
            IAssociation association = factory.createAssociation();
            if (name != null) association.setName(name);
            association.setFrom(classes.get(from));
            association.setTo(classes.get(to));
            IAssociationEnd source = (IAssociationEnd) association.getFromEnd();
            IAssociationEnd target = (IAssociationEnd) association.getToEnd();
            source.setMultiplicity(fromMultiplicity);
            target.setMultiplicity(toMultiplicity);
            source.setNavigable(IAssociationEnd.NAVIGABLE_NAV_UNSPECIFIED);
            target.setNavigable(directed ? IAssociationEnd.NAVIGABLE_NAV_NAVIGABLE : IAssociationEnd.NAVIGABLE_NAV_UNSPECIFIED);
            edge(from, to, name, association);
        }

        void dependency(String from, String to, String name, Point... ignored) {
            IDependency dependency = factory.createDependency();
            if (name != null) dependency.setName(name);
            dependency.setFrom(classes.get(from));
            dependency.setTo(classes.get(to));
            edge(from, to, name, dependency);
        }

        private void edge(String from, String to, String label, IModelElement model) {
            Edge edge = new Edge();
            edge.from = from; edge.to = to; edge.label = label; edge.model = model;
            edges.add(edge);
        }

        private boolean isInterface(String name) { return name.startsWith("I") && Character.isUpperCase(name.charAt(1)); }

        /** Đặt các hộp theo lưới với giới hạn bề ngang cho trước, trả về kích thước toàn hình. */
        private int[] place(String[][] grid, int limit) {
            for (Box box : boxes.values()) box.size(limit, isInterface(box.name));
            int columns = 0;
            for (String[] row : grid) columns = Math.max(columns, row.length);
            int[] widths = new int[columns];
            for (String[] row : grid) for (int c = 0; c < row.length; c++) {
                if (!row[c].equals(".")) widths[c] = Math.max(widths[c], boxes.get(row[c]).width);
            }
            int[] gaps = new int[columns];
            Arrays.fill(gaps, GAP_X);
            for (String[] row : grid) for (int c = 0; c + 1 < row.length; c++) {
                for (Edge edge : edges) {
                    if (edge.label == null) continue;
                    boolean pair = edge.from.equals(row[c]) && edge.to.equals(row[c + 1])
                        || edge.to.equals(row[c]) && edge.from.equals(row[c + 1]);
                    if (pair) gaps[c] = Math.max(gaps[c], textWidth(edge.label) * 6 / 5 + 36);
                }
            }
            int y = 20, total = 20;
            for (String[] row : grid) {
                int x = 20, tallest = 0;
                for (int c = 0; c < row.length; c++) {
                    if (!row[c].equals(".")) {
                        Box box = boxes.get(row[c]);
                        box.x = x + (widths[c] - box.width) / 2;
                        box.y = y;
                        tallest = Math.max(tallest, box.height);
                    }
                    x += widths[c] + gaps[c];
                }
                y += tallest + GAP_Y;
            }
            for (int c = 0; c < columns; c++) total += widths[c] + (c + 1 < columns ? gaps[c] : 0);
            // chừa chỗ cho dòng chữ bản quyền của VP ở góc dưới phải, để nó không đè lên nội dung hộp
            int bottom = y - GAP_Y, lowest = bottom;
            for (Box box : boxes.values()) {
                if (box.y + box.height > bottom - 26 && box.x + box.width > total + 20 - 330) box.height += 26;
                lowest = Math.max(lowest, box.y + box.height);
            }
            return new int[] {total + 20, lowest + 20};
        }

        // ---------- định tuyến vuông góc: tìm đường ngắn, ít gấp khúc, không đè lên nhau ----------
        private final int[][] STEPS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

        /** Các ô xuất phát quanh một hộp: {x, y, hướng đi ra, điểm trên cạnh x, y, độ lệch khỏi giữa cạnh}. */
        private List<int[]> ports(Box box) {
            List<int[]> ports = new ArrayList<>();
            int left = box.x / STEP - CLEAR, right = (box.x + box.width + STEP - 1) / STEP + CLEAR;
            int top = box.y / STEP - CLEAR, bottom = (box.y + box.height + STEP - 1) / STEP + CLEAR;
            for (int x = (box.x + 14) / STEP + 1; x * STEP <= box.x + box.width - 14; x++) {
                int off = Math.abs(x * STEP - (box.x + box.width / 2));
                ports.add(new int[] {x, top, 3, x * STEP, box.y, off});
                ports.add(new int[] {x, bottom, 1, x * STEP, box.y + box.height, off});
            }
            for (int y = (box.y + 12) / STEP + 1; y * STEP <= box.y + box.height - 12; y++) {
                int off = Math.abs(y * STEP - (box.y + box.height / 2));
                ports.add(new int[] {left, y, 2, box.x, y * STEP, off});
                ports.add(new int[] {right, y, 0, box.x + box.width, y * STEP, off});
            }
            return ports;
        }

        private int portPenalty(int[] port, List<Point> taken) {
            int penalty = port[5] / 4;
            for (Point point : taken) {
                int distance = Math.abs(point.x - port[3]) + Math.abs(point.y - port[4]);
                if (distance < 24) penalty += 600;
                else if (distance < 36) penalty += 60;
            }
            return penalty;
        }

        private void route(int width, int height) {
            int nx = width / STEP + CLEAR + 2, ny = height / STEP + CLEAR + 2;
            boolean[][] blocked = new boolean[nx][ny];
            for (Box box : boxes.values()) {
                for (int x = 0; x < nx; x++) for (int y = 0; y < ny; y++) {
                    if (x * STEP > box.x - CLEAR * STEP && x * STEP < box.x + box.width + CLEAR * STEP
                        && y * STEP > box.y - CLEAR * STEP && y * STEP < box.y + box.height + CLEAR * STEP) blocked[x][y] = true;
                }
            }
            int[][] used = new int[nx][ny]; // bit 1: có nét ngang, bit 2: có nét dọc
            List<Point> taken = new ArrayList<>();
            List<Edge> order = new ArrayList<>(edges);
            order.sort(java.util.Comparator.comparingInt(edge -> {
                Box a = boxes.get(edge.from), b = boxes.get(edge.to);
                return Math.abs(a.x + a.width / 2 - b.x - b.width / 2) + Math.abs(a.y + a.height / 2 - b.y - b.height / 2);
            }));
            for (Edge edge : order) {
                Map<Integer, int[]> goals = new HashMap<>();
                for (int[] port : ports(boxes.get(edge.to))) {
                    if (port[0] >= 0 && port[1] >= 0 && port[0] < nx && port[1] < ny && !blocked[port[0]][port[1]]) {
                        goals.put((port[0] * ny + port[1]) * 4 + (port[2] + 2) % 4, port);
                    }
                }
                int states = nx * ny * 4;
                int[] cost = new int[states + 1], previous = new int[states + 1];
                Arrays.fill(cost, Integer.MAX_VALUE);
                Map<Integer, int[]> starts = new HashMap<>();
                java.util.PriorityQueue<int[]> queue = new java.util.PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
                for (int[] port : ports(boxes.get(edge.from))) {
                    if (port[0] < 0 || port[1] < 0 || port[0] >= nx || port[1] >= ny || blocked[port[0]][port[1]]) continue;
                    int state = (port[0] * ny + port[1]) * 4 + port[2];
                    cost[state] = portPenalty(port, taken);
                    previous[state] = -1;
                    starts.put(state, port);
                    queue.add(new int[] {cost[state], state});
                }
                int last = -1;
                while (!queue.isEmpty()) {
                    int[] head = queue.poll();
                    int state = head[1];
                    if (state == states) { last = previous[states]; break; }
                    if (head[0] > cost[state]) continue;
                    int x = state / 4 / ny, y = state / 4 % ny, direction = state % 4;
                    int[] goal = goals.get(state);
                    if (goal != null) {
                        int total = cost[state] + portPenalty(goal, taken);
                        if (total < cost[states]) {
                            cost[states] = total;
                            previous[states] = state;
                            queue.add(new int[] {total, states});
                        }
                    }
                    for (int turn : new int[] {0, 1, 3}) {
                        int next = (direction + turn) % 4;
                        int a = x + STEPS[next][0], b = y + STEPS[next][1];
                        if (a < 0 || b < 0 || a >= nx || b >= ny || blocked[a][b]) continue;
                        int axis = next % 2 == 0 ? 1 : 2;
                        int step = STEP;
                        if (turn != 0) step += 40 + (used[x][y] != 0 ? 80 : 0);
                        if ((used[a][b] & axis) != 0) step += 400;
                        if ((used[a][b] & (3 - axis)) != 0) step += 30;
                        for (int near = -2; near <= 2; near++) {
                            if (near == 0) continue;
                            int c = a + (axis == 2 ? near : 0), d = b + (axis == 1 ? near : 0);
                            if (c >= 0 && d >= 0 && c < nx && d < ny && (used[c][d] & axis) != 0) step += 18 / Math.abs(near);
                        }
                        int target = (a * ny + b) * 4 + next;
                        if (cost[state] + step < cost[target]) {
                            cost[target] = cost[state] + step;
                            previous[target] = state;
                            queue.add(new int[] {cost[target], target});
                        }
                    }
                }
                if (last < 0) throw new IllegalStateException(figure + " no route " + edge.from + " -> " + edge.to);
                List<int[]> cells = new ArrayList<>();
                for (int state = last; state >= 0; state = previous[state]) {
                    cells.add(0, new int[] {state / 4 / ny, state / 4 % ny, state});
                }
                int[] start = starts.get(cells.get(0)[2]), end = goals.get(last);
                for (int i = 0; i < cells.size(); i++) {
                    int[] cell = cells.get(i);
                    for (int j = Math.max(0, i - 1); j < Math.min(cells.size() - 1, i + 1); j++) {
                        used[cell[0]][cell[1]] |= cells.get(j)[1] == cells.get(j + 1)[1] ? 1 : 2;
                    }
                }
                taken.add(new Point(start[3], start[4]));
                taken.add(new Point(end[3], end[4]));
                List<Point> path = new ArrayList<>();
                path.add(new Point(start[3], start[4]));
                for (int i = 1; i + 1 < cells.size(); i++) {
                    int[] a = cells.get(i - 1), b = cells.get(i), c = cells.get(i + 1);
                    if ((b[0] - a[0]) != (c[0] - b[0]) || (b[1] - a[1]) != (c[1] - b[1])) {
                        path.add(new Point(b[0] * STEP, b[1] * STEP));
                    }
                }
                path.add(new Point(end[3], end[4]));
                edge.path = path;
            }
        }

        /** Chỗ đặt nhãn: sát một đoạn của đường, không đè lên hộp, nét khác hay nhãn khác. */
        private Rectangle label(Edge edge, List<Rectangle> placed, int width, int height) {
            int w = textWidth(edge.label) * 6 / 5 + 16, h = LINE + 2;
            Rectangle best = null;
            double bestScore = Double.MAX_VALUE;
            for (int i = 0; i + 1 < edge.path.size(); i++) {
                Point a = edge.path.get(i), b = edge.path.get(i + 1);
                for (int t = 1; t <= 9; t++) {
                    int x = a.x + (b.x - a.x) * t / 10, y = a.y + (b.y - a.y) * t / 10;
                    Rectangle[] spots = a.y == b.y
                        ? new Rectangle[] {new Rectangle(x - w / 2, y - h - 2, w, h), new Rectangle(x - w / 2, y + 2, w, h)}
                        : new Rectangle[] {new Rectangle(x + 4, y - h / 2, w, h), new Rectangle(x - w - 4, y - h / 2, w, h)};
                    for (Rectangle spot : spots) {
                        double score = Math.abs(t - 5);
                        if (spot.x < 0 || spot.y < 0 || spot.x + w > width || spot.y + h > height) score += 5000;
                        for (Box box : boxes.values()) {
                            if (spot.intersects(new Rectangle(box.x, box.y, box.width, box.height))) score += 1000;
                        }
                        for (Rectangle other : placed) if (spot.intersects(other)) score += 1000;
                        for (Edge line : edges) {
                            for (int j = 0; j + 1 < line.path.size(); j++) {
                                Point c = line.path.get(j), d = line.path.get(j + 1);
                                Rectangle segment = new Rectangle(Math.min(c.x, d.x), Math.min(c.y, d.y),
                                    Math.abs(c.x - d.x) + 1, Math.abs(c.y - d.y) + 1);
                                if (spot.intersects(segment)) score += 200;
                            }
                            for (Point end : new Point[] {line.path.get(0), line.path.get(line.path.size() - 1)}) {
                                if (spot.intersects(new Rectangle(end.x - 16, end.y - 16, 32, 32))) score += 100;
                            }
                        }
                        if (score < bestScore) { bestScore = score; best = spot; }
                    }
                }
            }
            if (bestScore >= 200) System.out.println("label " + figure + " '" + edge.label + "' score " + (int) bestScore);
            return best;
        }

        void build() throws Exception {
            tokenLimit = 999;
            String[] rows = GRID.get(figure);
            String[][] grid = new String[rows.length][];
            for (int i = 0; i < rows.length; i++) grid[i] = rows[i].split(" ");
            Set<String> placed = new HashSet<>();
            for (String[] row : grid) placed.addAll(Arrays.asList(row));
            placed.remove(".");
            if (!placed.equals(boxes.keySet())) throw new IllegalStateException(figure + " grid " + placed + " / " + boxes.keySet());

            int best = 0;
            double bestSize = 0;
            for (int limit = 160; limit <= 520; limit += 10) {
                int[] size = place(grid, limit);
                double points = Math.min(PAGE_WIDTH / size[0], PAGE_HEIGHT / size[1]) * FONT;
                if (points > bestSize + 0.02) { bestSize = points; best = limit; }
            }
            int[] size = place(grid, best);
            System.out.println("size " + figure + " " + String.format("%.1f", Math.min(bestSize, 13)) + "pt "
                + size[0] + "x" + size[1]);

            Map<String, IDiagramElement> shapes = new HashMap<>();
            for (Box box : boxes.values()) {
                IClassUIModel shape = (IClassUIModel) diagrams.createDiagramElement(diagram, classes.get(box.name));
                shape.setShowEmptyCompartments(IClassDiagramUIModel.SHOW_CLASS_EMPTY_COMPARTMENTS_YES);
                shape.setShowOperationSignature(true);
                shape.setShowParameterNameInOperationSignature(true);
                shape.setShowOperationParameterDirection(false);
                shape.setShowClassMemberMultiplicity(false);
                shape.setShowReceptionType(0); // 0 = Hide all
                shape.setShowEllipsisForUnshownMembers(2); // 2 = không hiện dấu ...
                // VP chỉ áp dụng danh sách ẩn khi chế độ hiển thị là "tùy chỉnh"
                shape.setShowAttributeType(IClassUIModel.ATTR_SHOW_TYPE_CUSTOMIZED);
                shape.setShowOperationType(IClassUIModel.OP_SHOW_TYPE_CUSTOMIZED);
                shape.setHiddenAttributeModels(box.hiddenAttributes.toArray(new IAttribute[0]));
                shape.setHiddenOperationModels(box.hiddenOperations.toArray(new IOperation[0]));
                shape.setWrapMembers(true);
                shape.setBounds(box.x, box.y, box.width, box.height);
                shape.resetCaption();
                font(shape);
                shapes.put(box.name, shape);
            }
            route(size[0], size[1]);
            List<Rectangle> labels = new ArrayList<>();
            for (Edge edge : edges) {
                IDiagramElement connector = diagrams.createConnector(diagram, edge.model, shapes.get(edge.from),
                    shapes.get(edge.to), edge.path.toArray(new Point[0]));
                font(connector);
                connector.resetCaption();
                if (edge.label != null) {
                    Rectangle spot = label(edge, labels, size[0], size[1]);
                    labels.add(spot);
                    connector.getCaptionUIModel().setBounds(spot.x, spot.y, spot.width, spot.height);
                    connector.setRequestResetCaption(false);
                }
            }
            export(diagram, figure);
        }
    }

private static final String[] REPORT_MEMBERS = {"reportId", "reportType", "submissionStatus", "attachmentFileId",
        "processScore", "lecturerComment", "recordProcessEvaluation"};
    private static final String[] TOPIC_MEMBERS = {"topicId", "periodId", "supervisorId", "status"};

    private void vopc1b() throws Exception {
        Vopc v = new Vopc("2_9_1b", "VOPC UC 2.9 (Giao dien he thong con)");
        int c = 740;
        v.box(F, c, 30, "viewTopicReports", "displayReportList", "downloadReportFile", "saveFile",
            "submitProcessScore", "showEvaluationSaved", "sendOverdueReminder", "showReminderSent");
        v.box(M, c, 290, "list", "download", "evaluate", "remind");
        v.box(PR, 360, 500, REPORT_MEMBERS);
        v.box(IF, 1120, 500, "retrieveAttachment");
        v.box(IN, 400, 750, "broadcastNotification");
        v.box(IA, 1100, 660, "recordImmutableLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, PR, "1", "0..*", true, null, v.down(M, PR, 500));
        v.dependency(M, IF, null, v.down(M, IF, 1010));
        v.dependency(M, IN, null, v.elbow(M, IN, c - 15));
        v.dependency(M, IA, null, v.elbow(M, IA, c + 15));
        v.build();
    }

    private void vopc2b() throws Exception {
        Vopc v = new Vopc("2_9_2b", "VOPC UC 2.9 (Bao mat)");
        int c = 900;
        v.box(F, c, 30, "downloadReportFile", "displayOutcome");
        v.box(M, c, 200, "download", "verifyReport");
        v.box(SF, 420, 390, "doFilterInternal");
        v.box(ST, 420, 650, "validate"); // đặt thấp để dòng chữ Community không đè lên hộp
        v.box(EH, 1100, 390, "status");
        v.box(SR, 1100, 560, "record");
        v.box(IF, 1700, 390, "retrieveAttachment");
        v.box(IA, 1700, 560, "recordRejectedLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.dependency(M, SF, "protected by", v.down(M, SF, 690));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 420));
        v.dependency(M, EH, "exception handled by", v.down(M, EH, 1000));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 1100));
        v.dependency(M, IF, null, new Point(v.right(M), v.middle(M)), new Point(1700, v.middle(M)),
            new Point(1700, v.of(IF).y));
        v.dependency(SR, IA, null, new Point(v.right(SR), v.middle(SR)), new Point(v.of(IA).x, v.middle(SR)));
        v.build();
    }

    private void vopc3b() throws Exception {
        Vopc v = new Vopc("2_9_3b", "VOPC UC 2.9 (Persistence va Transaction)");
        int c = 800;
        v.box(F, c, 30, "submitProcessScore", "showEvaluationSaved", "sendOverdueReminder", "showReminderSent");
        v.box(M, c, 210, "evaluate", "remind", "verifyTopic", "verifyEvaluation", "verifyReminder");
        v.box(D, 420, 420, "findTopicByIdForUpdate", "findReportById", "findReportsByTopic", "findPeriodById",
            "findActiveMembers", "saveProgressReport");
        v.box(AD, 990, 420, "getIntConfigValue", "countRecentReminders");
        v.box(RT, 180, 680, TOPIC_MEMBERS);
        v.box(RP, 440, 680, "periodId", "reportDeadline");
        v.box(PR, 780, 680, REPORT_MEMBERS);
        v.box(IN, 1560, 420, "broadcastNotification");
        v.box(IA, 1560, 560, "recordImmutableLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, D, "1", "1", true, null, v.down(M, D, 540));
        v.association(M, AD, "1", "1", true, null, v.down(M, AD, 990));
        int trunk = 1230;
        for (String target : new String[] {IN, IA}) {
            v.dependency(M, target, null, new Point(v.right(M), v.middle(M)), new Point(trunk, v.middle(M)),
                new Point(trunk, v.middle(target)), new Point(v.of(target).x, v.middle(target)));
        }
        v.association(D, RT, "1", "0..*", true, null, v.down(D, RT, 270));
        v.association(D, RP, "1", "0..*", true, null, v.down(D, RP, 470));
        v.association(D, PR, "1", "0..*", true, null,
            new Point(v.right(D), v.middle(D)), new Point(660, v.middle(D)), new Point(660, v.of(PR).y));
        v.dependency(M, PR, null, v.down(M, PR, 750));
        v.build();
    }

    private void vopc4b() throws Exception {
        Vopc v = new Vopc("2_9_4b", "VOPC UC 2.9 (Phan tan Web API)");
        int c = 700;
        v.box(F, c, 30, "viewTopicReports", "displayReportList", "downloadReportFile", "saveFile",
            "submitProcessScore", "showEvaluationSaved", "sendOverdueReminder", "showReminderSent");
        v.box(C, c, 300, "getTopicReports", "getReportFile", "putReportEvaluation", "postOverdueReminder");
        v.box(M, c - 300, 520, "list", "download", "evaluate", "remind");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c - 150));
        v.build();
    }

    private void vopc5b() throws Exception {
        Vopc v = new Vopc("2_9_5b", "VOPC UC 2.9 (Thiet ke cuoi cung)");
        int c = 1150;
        v.box(F, c, 30, "viewTopicReports", "displayReportList", "downloadReportFile", "saveFile",
            "submitProcessScore", "showEvaluationSaved", "sendOverdueReminder", "showReminderSent", "displayOutcome");
        v.box(C, c, 300, "getTopicReports", "getReportFile", "putReportEvaluation", "postOverdueReminder");
        v.box(SF, 330, 300, "doFilterInternal");
        v.box(ST, 330, 470, "validate");
        v.box(M, c, 490, "list", "download", "evaluate", "remind", "verifyReport", "verifyTopic",
            "verifyEvaluation", "verifyReminder");
        v.box(D, 800, 760, "findTopicById", "findTopicByIdForUpdate", "findReportById", "findReportsByTopic",
            "findPeriodById", "findActiveMembers", "saveProgressReport");
        v.box(AD, 1450, 760, "getIntConfigValue", "countRecentReminders");
        v.box(RP, 330, 1030, "periodId", "reportDeadline");
        v.box(RT, 640, 1030, TOPIC_MEMBERS);
        v.box(PR, 1150, 1030, REPORT_MEMBERS);
        v.box(EH, 2150, 300, "status");
        v.box(SR, 2150, 450, "record");
        v.box(IF, 2150, 600, "retrieveAttachment");
        v.box(IN, 2150, 740, "broadcastNotification");
        v.box(IA, 2150, 880, "recordImmutableLog", "recordRejectedLog");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.dependency(C, SF, "protected by",
            new Point(v.of(C).x, v.middle(SF)), new Point(v.right(SF), v.middle(SF)));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 330));
        v.dependency(C, EH, "exception handled by",
            new Point(v.right(C), v.middle(EH)), new Point(v.of(EH).x, v.middle(EH)));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 2150));
        v.dependency(SR, IA, null, new Point(v.right(SR), v.middle(SR)), new Point(2500, v.middle(SR)),
            new Point(2500, v.middle(IA)), new Point(v.right(IA), v.middle(IA)));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c));
        v.association(M, D, "1", "1", true, null, v.down(M, D, 900));
        v.association(M, AD, "1", "1", true, null, v.down(M, AD, 1400));
        int trunk = 1750;
        for (String target : new String[] {IF, IN, IA}) {
            v.dependency(M, target, null, new Point(v.right(M), v.middle(M)), new Point(trunk, v.middle(M)),
                new Point(trunk, v.middle(target)), new Point(v.of(target).x, v.middle(target)));
        }
        v.association(D, RP, "1", "0..*", true, null,
            new Point(v.of(D).x, v.middle(D)), new Point(330, v.middle(D)), new Point(330, v.of(RP).y));
        v.association(D, RT, "1", "0..*", true, null, v.down(D, RT, 690));
        v.association(D, PR, "1", "0..*", true, null, v.down(D, PR, 965));
        v.dependency(M, PR, null, v.down(M, PR, 1200));
        v.association(RT, PR, "1", "0..*", false, null,
            new Point(v.right(RT), v.middle(RT)), new Point(v.of(PR).x, v.middle(RT)));
        v.build();
    }
}
