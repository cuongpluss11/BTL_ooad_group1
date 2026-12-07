import java.awt.Point;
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
    private static final int CHAR = 5; // bề ngang trung bình một ký tự (px)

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
        int half() { return isActor ? 25 : (name.length() * 6 + 36) / 2; }
    }

    private static final class Msg {
        Line from, to; String text; int y; boolean isReturn; Object operand;
    }

    private static final class Note {
        Line at; String[] rows; int y;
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
        int y = 130, last = 130;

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
            y += from.equals(to) ? 56 : 44;
            if (from.equals(to)) last += 22;
        }
        void ret(String from, String to, String text) { add(from, to, text, true); y += 44; }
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
            note.at = lines.get(at); note.rows = text.split("\n"); note.y = y - 22;
            notes.add(note);
            y += note.rows.length * 14 + 12;
        }
        void alt(String guard, String first, String end) {
            Fragment fragment = new Fragment();
            fragment.top = y - 24; fragment.first = lines.get(first); fragment.last = lines.get(end);
            fragment.depth = stack.size();
            fragments.add(fragment);
            stack.push(fragment);
            operand(fragment, guard, fragment.top);
            y += 24;
        }
        void otherwise(String guard) {
            Fragment fragment = stack.peek();
            fragment.operands.get(fragment.operands.size() - 1).bottom = y - 18;
            operand(fragment, guard, y - 18);
            y += 50;
        }
        void end() {
            Fragment fragment = stack.pop();
            fragment.bottom = y - 18;
            fragment.operands.get(fragment.operands.size() - 1).bottom = fragment.bottom;
            y += 20;
        }
        private void operand(Fragment fragment, String guard, int top) {
            Operand operand = new Operand();
            operand.guard = guard; operand.top = top;
            fragment.operands.add(operand);
        }

        /** Giãn các đường đời vừa đủ cho nhãn thông điệp và ghi chú. */
        private void place() {
            List<Line> order = new ArrayList<>(lines.values());
            order.get(0).x = 60;
            for (int k = 1; k < order.size(); k++) {
                Line line = order.get(k), previous = order.get(k - 1);
                int x = previous.x + previous.half() + line.half() + 20;
                for (int number = 1; number <= messages.size(); number++) {
                    Msg message = messages.get(number - 1);
                    int width = (message.text.length() + 4) * CHAR + 30;
                    if (message.from == message.to) {
                        if (order.indexOf(message.from) == k - 1) x = Math.max(x, previous.x + width + 20);
                        continue;
                    }
                    int a = order.indexOf(message.from), b = order.indexOf(message.to);
                    if (Math.max(a, b) == k) x = Math.max(x, order.get(Math.min(a, b)).x + width);
                }
                for (Note note : notes) {
                    if (order.indexOf(note.at) == k - 1) x = Math.max(x, previous.x + noteWidth(note) + 30);
                }
                line.x = x;
            }
        }

        private int noteWidth(Note note) {
            int longest = 0;
            for (String row : note.rows) longest = Math.max(longest, row.length());
            return longest * 7 + 40;
        }

        void build(String figure, String title) throws Exception {
            place();
            IInteractionDiagramUIModel diagram = (IInteractionDiagramUIModel)
                diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_INTERACTION_DIAGRAM);
            diagram.setName("Hinh " + figure.replace('_', '.') + " - " + title);
            diagram.setShowSequenceNumbers(true);
            diagram.setShowActivations(true);
            int height = y - 20;

            // khung alt vẽ trước để nằm dưới các thanh kích hoạt và thông điệp
            Map<Operand, IInteractionOperand> operandModels = new HashMap<>();
            for (Fragment fragment : fragments) {
                ICombinedFragment combined = factory.createCombinedFragment();
                combined.setInteractionOperator("alt");
                int left = fragment.first.x - 40 + fragment.depth * 20;
                int right = fragment.last.x + 140 - fragment.depth * 20;
                IShapeUIModel frame = (IShapeUIModel) diagrams.createDiagramElement(diagram, combined);
                frame.setBounds(left, fragment.top, right - left, fragment.bottom - fragment.top);
                for (Operand operand : fragment.operands) {
                    IInteractionOperand model = combined.createInteractionOperand();
                    IInteractionConstraint guard = factory.createInteractionConstraint();
                    guard.setConstraint(operand.guard);
                    model.setGuard(guard);
                    operandModels.put(operand, model);
                    IShapeUIModel shape = (IShapeUIModel) diagrams.createDiagramElement(diagram, model);
                    shape.setBounds(left, operand.top, right - left, operand.bottom - operand.top);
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
                    lifeLine.setBaseClassifier(classes.get(line.name));
                    line.model = lifeLine;
                    line.shape = diagrams.createDiagramElement(diagram, lifeLine);
                }
                line.shape.setBounds(line.x - line.half(), 40, line.half() * 2, height);
                for (int[] span : line.spans) {
                    if (line.isActor) continue;
                    IActivation activation = factory.createActivation();
                    ((IInteractionLifeLine) line.model).addActivation(activation);
                    IDiagramElement bar = diagrams.createDiagramElement(diagram, activation);
                    bar.setBounds(line.x - 5, span[0], 10, Math.max(span[1] - span[0], 20));
                    line.activations.add(activation);
                    line.bars.add(bar);
                }
                if (line.isActor) line.spans.clear();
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
                shape.setBounds(note.at.x + 12, note.y, noteWidth(note), note.rows.length * 14 + 10);
                shape.resetCaption();
            }
            export(diagram, figure);
        }

        private IMessage draw(IDiagramUIModel diagram, int number, Msg row) {
            IMessage message = factory.createMessage();
            message.setName(row.text);
            message.setSequenceNumber(String.valueOf(number));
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
                points = new Point[] {new Point(x, row.y), new Point(x + 40, row.y),
                    new Point(x + 40, row.y + 22), new Point(x, row.y + 22)};
            } else {
                int direction = row.to.x > row.from.x ? 1 : -1;
                points = new Point[] {new Point(row.from.x + (source >= 0 ? 5 * direction : 0), row.y),
                    new Point(row.to.x - (target >= 0 ? 5 * direction : 0), row.y)};
            }
            diagrams.createConnector(diagram, message, from, to, points).resetCaption();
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
        s.y += 16;
        s.alt("tải tệp báo cáo", S, AUDIT);
        s.y += 20;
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
        s.y += 16;
        s.alt("không hướng dẫn đề tài của báo cáo", SEC, AUDIT);
        s.y += 20;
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
        s.y += 12;
        s.open(FILE); s.call(MGR, FILE, RETRIEVE);
        s.y += 12;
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
        s.y += 10;
        s.pair(MGR, REP, RECORD, "void");
        s.pair(MGR, DB, "saveProgressReport(report)", "savedReport");
        s.pair(MGR, AUDIT, SCORE_LOG, "auditLog");
        s.note(MGR, "nhật ký giữ điểm cũ và điểm mới");
        s.y += 10;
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
        s.y += 10;
        s.pair(MGR, DB, "findActiveMembers(topicId)", "groupMembers");
        s.pair(MGR, NOTIF, REMIND_NOTIFY, "void");
        s.pair(MGR, AUDIT, REMIND_LOG, "auditLog");
    }

    private void sequence3a() throws Exception {
        Seq s = seq(FORM, MGR, DB, ADMIN, REP, NOTIF, AUDIT);
        s.alt("chấm điểm quá trình", S, AUDIT);
        s.y += 20;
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
        s.y += 20;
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
        s.y += 16;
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
        s.y += 12;
        s.pair(MGR, FILE, RETRIEVE, "fileData");
        s.note(MGR, "tệp mất hoặc chưa sạch: 404");
        s.y += 10;
        s.ret(MGR, API, "fileData"); s.close(MGR);
        s.ret(API, SEC, "HTTP 200 OK (tệp đính kèm)"); s.close(API);
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.y += 16;
        s.alt("HTTP 200", S, FORM);
        s.y += 20;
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
        s.y += 10;
        evaluation(s);
        s.ret(MGR, API, "savedReport"); s.close(MGR);
        respond(s, "HTTP 200 OK (ProgressReportDTO)");
        s.ret(FORM, S, "showEvaluationSaved()"); s.close(FORM);

        s.otherwise("nhắc nộp báo cáo quá hạn");
        s.open(FORM); s.call(S, FORM, "sendOverdueReminder(topicId)");
        request(s, "POST /api/topics/{topicId}/reports/remind (Cookie + CSRF)", "postOverdueReminder(topicId)");
        s.open(MGR); s.call(API, MGR, REMIND);
        s.note(MGR, "@Transactional (REQUIRED)\nsai quyền: 403 như nhánh tải tệp");
        s.y += 10;
        reminder(s);
        s.ret(MGR, API, "void"); s.close(MGR);
        respond(s, "HTTP 204 No Content");
        s.ret(FORM, S, "showReminderSent()"); s.close(FORM);
        s.end();
        s.build("2_9_5a", "Sequence UC 2.9 (Thiet ke cuoi cung)");
    }

    // ============================== BIỂU ĐỒ LỚP VOPC ==============================
    private final class Vopc {
        final IClassDiagramUIModel diagram;
        final String figure;
        final Map<String, IDiagramElement> shapes = new HashMap<>();
        final Map<String, Rectangle> bounds = new HashMap<>();

        Vopc(String figure, String title) {
            this.figure = figure;
            diagram = (IClassDiagramUIModel) diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_CLASS_DIAGRAM);
            diagram.setName("Hinh " + figure.replace('_', '.') + " - " + title);
            diagram.setShowClassEmptyCompartments(IClassDiagramUIModel.SHOW_CLASS_EMPTY_COMPARTMENTS_YES);
        }

        /** Đặt lớp theo tâm ngang và mép trên; members là các khóa thành viên được hiện. */
        void box(String name, int centre, int top, String... members) {
            Set<String> shown = new HashSet<>(Arrays.asList(members));
            List<IAttribute> hiddenAttributes = new ArrayList<>();
            List<IOperation> hiddenOperations = new ArrayList<>();
            int longest = name.length() + 4, rows = 0;
            for (Map.Entry<String, IAttribute> entry : attributes.get(name).entrySet()) {
                if (!shown.contains(entry.getKey())) { hiddenAttributes.add(entry.getValue()); continue; }
                longest = Math.max(longest, texts.get(name + "." + entry.getKey()).length());
                rows++;
            }
            for (Map.Entry<String, IOperation> entry : operations.get(name).entrySet()) {
                if (!shown.contains(entry.getKey())) { hiddenOperations.add(entry.getValue()); continue; }
                longest = Math.max(longest, texts.get(name + "." + entry.getKey()).length());
                rows++;
            }
            int width = Math.max((int) (longest * 5.7) + 20, 200);
            int height = 55 + rows * 15 + (name.startsWith("I") && Character.isUpperCase(name.charAt(1)) ? 15 : 0);

            IClassUIModel shape = (IClassUIModel) diagrams.createDiagramElement(diagram, classes.get(name));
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
            shape.setHiddenAttributeModels(hiddenAttributes.toArray(new IAttribute[0]));
            shape.setHiddenOperationModels(hiddenOperations.toArray(new IOperation[0]));
            Rectangle area = new Rectangle(centre - width / 2, top, width, height);
            shape.setBounds(area.x, area.y, area.width, area.height);
            shape.resetCaption();
            shapes.put(name, shape);
            bounds.put(name, area);
        }

        Rectangle of(String name) { return bounds.get(name); }
        int middle(String name) { return of(name).y + of(name).height / 2; }
        int right(String name) { return of(name).x + of(name).width; }
        int bottom(String name) { return of(name).y + of(name).height; }

        /** Đường thẳng đứng tại x từ đáy lớp trên xuống đỉnh lớp dưới. */
        Point[] down(String from, String to, int x) {
            return new Point[] {new Point(x, bottom(from)), new Point(x, of(to).y)};
        }
        /** Đi xuống tại x rồi rẽ ngang vào cạnh bên của lớp đích. */
        Point[] elbow(String from, String to, int x) {
            int end = x < of(to).x ? of(to).x : right(to);
            return new Point[] {new Point(x, bottom(from)), new Point(x, middle(to)), new Point(end, middle(to))};
        }

        void association(String from, String to, String fromMultiplicity, String toMultiplicity, boolean directed,
                         String name, Point... points) {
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
            diagrams.createConnector(diagram, association, shapes.get(from), shapes.get(to), points).resetCaption();
        }

        void dependency(String from, String to, String name, Point... points) {
            IDependency dependency = factory.createDependency();
            if (name != null) dependency.setName(name);
            dependency.setFrom(classes.get(from));
            dependency.setTo(classes.get(to));
            diagrams.createConnector(diagram, dependency, shapes.get(from), shapes.get(to), points).resetCaption();
        }

        void build() throws Exception { export(diagram, figure); }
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
