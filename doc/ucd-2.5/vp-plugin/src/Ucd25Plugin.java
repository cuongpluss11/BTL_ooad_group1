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
 * Dựng 10 sơ đồ UC 2.5 (Nộp báo cáo) trong Visual Paradigm. Tham số: thư mục xuất kết quả.
 * Một mô hình lớp dùng chung; mỗi VOPC chỉ hiện các thành viên của bước tương ứng.
 */
public class Ucd25Plugin implements VPPlugin, VPPluginCommandLineSupport {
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
            System.out.println("save=" + projects.saveProjectAs(new File(out, "UC2.5-Nop-bao-cao.vpp")));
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

    private void defineClasses() {
        String domain = "Business Services::Domain::ResearchTopic";
        String external = "Business Services::ExternalSystemInterfaces";
        String middleware = "Middleware::Security Framework";

        String form = "ReportSubmissionForm";
        type("Presentation", form, false);
        operation(form, "getReportForm", "+getReportForm(topicId:String):void");
        operation(form, "submitReport", "+submitReport(topicId:String, reportType:ReportTypeEnum, summary:String, file:FileData):void");
        operation(form, "submitReport#File", "+submitReport(topicId:String, reportType:ReportTypeEnum, summary:String, file:File):void");
        operation(form, "displayReportForm", "+displayReportForm():void");
        operation(form, "displaySubmissionSuccess", "+displaySubmissionSuccess():void");
        operation(form, "displaySubmissionOutcome", "+displaySubmissionOutcome():void");

        type(middleware, "SecurityFilterChain", false);
        operation("SecurityFilterChain", "doFilterInternal",
            "+doFilterInternal(request:HttpServletRequest, response:HttpServletResponse, chain:FilterChain):void");
        type(middleware, "SessionTokenStore", false);
        operation("SessionTokenStore", "validate", "+validate(token:String):SessionContext");

        String api = "ProgressReportApiController";
        type("Application::Web API", api, false);
        operation(api, "getSubmissionContext", "+getSubmissionContext(topicId:String):ResponseEntity<ReportContextDTO>");
        operation(api, "postProgressReport",
            "+postProgressReport(topicId:String, dto:ReportSubmitDTO, file:MultipartFile):ResponseEntity<ProgressReportDTO>");

        String manager = "ReportTrackingManager";
        type("Application::Student & Lecturer Activities", manager, false);
        operation(manager, "getSubmissionContext", "+getSubmissionContext(studentId:String, topicId:String):ReportContextDTO");
        operation(manager, "submitProgressReport",
            "+submitProgressReport(studentId:String, topicId:String, dto:ReportSubmitDTO, file:FileData):ProgressReport");
        operation(manager, "verify", "-verifyStudentMembershipInTopic(studentId:String, topicId:String):void");
        operation(manager, "window", "-verifySubmissionWindow(topic:ResearchTopic, period:ResearchPeriod):void");
        operation(manager, "validate",
            "-validateReportTypeAndMilestone(dto:ReportSubmitDTO, previousReports:List<ProgressReport>):void");

        String db = "ResearchTopicDB";
        type("Business Services::Persistence", db, false);
        operation(db, "findTopicByIdForUpdate", "+findTopicByIdForUpdate(topicId:String):ResearchTopic");
        operation(db, "findReportByIdempotencyKey", "+findReportByIdempotencyKey(studentId:String, key:String):ProgressReport");
        operation(db, "saveIdempotencyRecord",
            "+saveIdempotencyRecord(studentId:String, key:String, topicId:String, reportId:String):void");
        operation(db, "findPeriodById", "+findPeriodById(periodId:String):ResearchPeriod");
        operation(db, "existsMembershipInTopic", "+existsMembershipInTopic(studentId:String, topicId:String):boolean");
        operation(db, "findReportsByTopic", "+findReportsByTopic(topicId:String):List<ProgressReport>");
        operation(db, "saveProgressReport", "+saveProgressReport(report:ProgressReport):ProgressReport");

        type(domain, "ResearchPeriod", false);
        attribute("ResearchPeriod", "periodId", "String");
        attribute("ResearchPeriod", "reportDeadline", "DateTime");
        attribute("ResearchPeriod", "defenseDate", "DateTime");
        type(domain, "ResearchTopic", false);
        attribute("ResearchTopic", "topicId", "String");
        attribute("ResearchTopic", "periodId", "String");
        attribute("ResearchTopic", "supervisorId", "String");
        attribute("ResearchTopic", "status", "TopicStatusEnum");

        String report = "ProgressReport";
        type(domain, report, false);
        attribute(report, "reportId", "String");
        attribute(report, "reportType", "ReportTypeEnum");
        attribute(report, "phaseNumber", "int");
        attribute(report, "versionNo", "int");
        attribute(report, "progressNote", "String");
        attribute(report, "submittedBy", "String");
        attribute(report, "submissionStatus", "ReportStatusEnum");
        attribute(report, "submittedAt", "DateTime");
        attribute(report, "attachmentFileId", "String");
        operation(report, "createWithDeadlineTag",
            "+createWithDeadlineTag(dto:ReportSubmitDTO, file:AttachmentMetadata, serverNow:DateTime):ProgressReport");

        type("Business Services::Domain::Attachment", "AttachmentMetadata", false);
        attribute("AttachmentMetadata", "fileId", "String");
        attribute("AttachmentMetadata", "storageKey", "String");
        attribute("AttachmentMetadata", "scanStatus", "ScanStatusEnum");

        type(external, "IFileSecurityAndStorageSystem", true);
        operation("IFileSecurityAndStorageSystem", "uploadSecureAttachment",
            "+uploadSecureAttachment(file:FileData, type:AttachmentType):AttachmentMetadata");
        type(external, "INotificationSystem", true);
        operation("INotificationSystem", "sendUserNotification",
            "+sendUserNotification(recipient:Account, notification:Notification):void");
        type(external, "IAuditLogSystem", true);
        operation("IAuditLogSystem", "recordImmutableLog", "+recordImmutableLog(event:AuditEvent):AuditLog");
        operation("IAuditLogSystem", "recordRejectedLog", "+recordRejectedLog(event:AuditEvent):void");
        type("Application::Web API", "ApiExceptionHandler", false);
        operation("ApiExceptionHandler", "status",
            "+status(error:ResponseStatusException, request:HttpServletRequest):ResponseEntity<ErrorDTO>");
        type(middleware, "SecurityIntrusionRecorder", false);
        operation("SecurityIntrusionRecorder", "record", "+record(request:HttpServletRequest, action:String, reason:String):void");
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

        Seq actor(String id) { return line(id, "Student", true); }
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
            y += 30;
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
                int right = fragment.last.x + 80 - fragment.depth * 20;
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
        FILE = "File", REP = "Rep", NOTIF = "Notif", AUDIT = "Audit", EXH = "Exh", RECORDER = "Recorder", S = "S";

    private Seq seq(String... ids) {
        Map<String, String> names = new HashMap<>(Map.of(FORM, "ReportSubmissionForm", SEC, "SecurityFilterChain",
            TOKEN, "SessionTokenStore", API, "ProgressReportApiController", MGR, "ReportTrackingManager",
            DB, "ResearchTopicDB", FILE, "IFileSecurityAndStorageSystem", REP, "ProgressReport",
            NOTIF, "INotificationSystem", AUDIT, "IAuditLogSystem"));
        names.put(EXH, "ApiExceptionHandler");
        names.put(RECORDER, "SecurityIntrusionRecorder");
        Seq seq = new Seq();
        seq.actor(S);
        for (String id : ids) seq.object(id, names.get(id));
        return seq;
    }

    private static final String UPLOAD = "uploadSecureAttachment(file, PROGRESS_REPORT)";
    private static final String CREATE = "createWithDeadlineTag(dto, attachmentMetadata, serverNow)";
    private static final String NOTIFY = "sendUserNotification(supervisorAccount, newReportNotif)";
    private static final String LOG = "recordImmutableLog(submitReportEvent)";

    private void sequence1a() throws Exception {
        Seq s = seq(FORM, MGR, FILE, REP, NOTIF, AUDIT);
        s.open(FORM); s.call(S, FORM, "submitReport(topicId, reportType, summary, file)");
        s.open(MGR); s.call(FORM, MGR, "submitProgressReport(studentId, topicId, dto, file)");
        s.pair(MGR, FILE, UPLOAD, "attachmentMetadata");
        s.pair(MGR, REP, CREATE, "progressReport");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.pair(MGR, AUDIT, LOG, "auditLog");
        s.ret(MGR, FORM, "progressReport"); s.close(MGR);
        s.ret(FORM, S, "displaySubmissionSuccess()"); s.close(FORM);
        s.build("2_5_1a", "Sequence UC 2.5 (Giao dien he thong con)");
    }

    private void sequence2a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, MGR, FILE, EXH, RECORDER, AUDIT);
        s.open(FORM); s.call(S, FORM, "submitReport(topicId, reportType, summary, file)");
        s.open(SEC); s.call(FORM, SEC, "doFilterInternal(request, response, chain)");
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(studentId, STUDENT)");
        s.open(MGR); s.call(SEC, MGR, "submitProgressReport(studentId, topicId, dto, file)");
        s.call(MGR, MGR, "verifyStudentMembershipInTopic(studentId, topicId)");
        s.y += 16;
        s.alt("sinh viên không thuộc đề tài", SEC, AUDIT);
        s.y += 20;
        s.ret(MGR, SEC, "<<exception>> ResponseStatusException(403)");
        s.open(EXH); s.call(SEC, EXH, "status(error, request)");
        s.open(RECORDER); s.call(EXH, RECORDER, "record(request, OBJECT_ACCESS_DENIED, reason)");
        s.open(AUDIT); s.call(RECORDER, AUDIT, "recordRejectedLog(rejectedEvent)");
        s.note(AUDIT, "REQUIRES_NEW");
        s.ret(AUDIT, RECORDER, "void"); s.close(AUDIT);
        s.ret(RECORDER, EXH, "void"); s.close(RECORDER);
        s.ret(EXH, SEC, "HTTP 403 Forbidden"); s.close(EXH);
        s.otherwise("là thành viên của đề tài");
        s.open(FILE); s.call(MGR, FILE, UPLOAD);
        s.note(FILE, "tối đa 50 MB, chặn tệp thực thi\nquét đồng bộ, fail-closed");
        s.y += 12;
        s.alt("tệp sạch và hợp lệ", SEC, FILE);
        s.ret(FILE, MGR, "attachmentMetadata");
        s.ret(MGR, SEC, "progressReport");
        s.otherwise("mã độc / tệp sai / ClamAV lỗi");
        s.ret(FILE, MGR, "<<exception>> SecurityFileException"); s.close(FILE);
        s.ret(MGR, SEC, "<<exception>> SecurityFileException"); s.close(MGR);
        s.end();
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displaySubmissionOutcome()"); s.close(FORM);
        s.build("2_5_2a", "Sequence UC 2.5 (Bao mat)");
    }

    private void sequence3a() throws Exception {
        Seq s = seq(FORM, MGR, DB, FILE, REP, NOTIF, AUDIT);
        s.open(FORM); s.call(S, FORM, "submitReport(topicId, reportType, summary, file)");
        s.open(MGR); s.call(FORM, MGR, "submitProgressReport(studentId, topicId, dto, file)");
        s.note(MGR, "@Transactional (REQUIRED)");
        s.pair(MGR, DB, "findTopicByIdForUpdate(topicId)", "topic");
        s.pair(MGR, DB, "findReportByIdempotencyKey(studentId, dto.idempotencyKey)", "previousResult");
        s.note(MGR, "khóa đã xử lý: trả báo cáo cũ và dừng\n(đã dùng cho đề tài khác: 409)");
        s.y += 10;
        s.pair(MGR, DB, "findPeriodById(topic.periodId)", "period");
        s.call(MGR, MGR, "verifySubmissionWindow(topic, period)");
        s.note(MGR, "chỉ nhận khi IN_PROGRESS / UNDER_EVALUATION\nvà trước defenseDate, sai thì 409");
        s.y += 10;
        s.pair(MGR, FILE, UPLOAD, "attachmentMetadata");
        s.note(MGR, "serverNow so với period.reportDeadline\n-> ON_TIME / LATE");
        s.y += 10;
        s.pair(MGR, REP, CREATE, "progressReport");
        s.pair(MGR, DB, "saveProgressReport(progressReport)", "savedReport");
        s.pair(MGR, DB, "saveIdempotencyRecord(studentId, dto.idempotencyKey, topicId, savedReport.reportId)", "void");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.pair(MGR, AUDIT, LOG, "auditLog");
        s.ret(MGR, FORM, "savedReport"); s.close(MGR);
        s.ret(FORM, S, "displaySubmissionSuccess()"); s.close(FORM);
        s.build("2_5_3a", "Sequence UC 2.5 (Persistence va Transaction)");
    }

    private void sequence4a() throws Exception {
        Seq s = seq(FORM, API, MGR);
        s.open(FORM); s.call(S, FORM, "getReportForm(topicId)");
        s.open(API); s.call(FORM, API, "GET /api/topics/{topicId}/reports/context");
        s.pair(API, MGR, "getSubmissionContext(studentId, topicId)", "reportContextDTO");
        s.ret(API, FORM, "HTTP 200 OK (ReportContextDTO)"); s.close(API);
        s.ret(FORM, S, "displayReportForm()"); s.close(FORM);
        s.open(FORM); s.call(S, FORM, "submitReport(topicId, reportType, summary, file)");
        s.open(API); s.call(FORM, API, "POST /api/topics/{topicId}/reports (multipart/form-data + Cookie + CSRF + Idempotency-Key)");
        s.note(API, "MultipartFile -> FileData\nIdempotency-Key -> dto.idempotencyKey");
        s.y += 10;
        s.pair(API, MGR, "submitProgressReport(studentId, topicId, dto, fileData)", "progressReport");
        s.ret(API, FORM, "HTTP 201 Created (ProgressReportDTO)"); s.close(API);
        s.ret(FORM, S, "displaySubmissionSuccess()"); s.close(FORM);
        s.build("2_5_4a", "Sequence UC 2.5 (Phan tan Web API)");
    }

    private void sequence5a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, API, MGR, DB, FILE, REP, NOTIF, EXH, RECORDER, AUDIT);
        s.open(FORM); s.call(S, FORM, "submitReport(topicId, reportType, summary, file)");
        s.open(SEC); s.call(FORM, SEC, "POST /api/topics/{topicId}/reports (multipart/form-data + Cookie + CSRF + Idempotency-Key)");
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(studentId, STUDENT)");
        s.open(API); s.call(SEC, API, "postProgressReport(topicId, dto, multipartFile)");
        s.note(API, "MultipartFile -> FileData\nIdempotency-Key -> dto.idempotencyKey");
        s.y += 10;
        s.open(MGR); s.call(API, MGR, "submitProgressReport(studentId, topicId, dto, fileData)");
        s.note(MGR, "@Transactional (REQUIRED)");
        s.call(MGR, MGR, "verifyStudentMembershipInTopic(studentId, topicId)");
        s.pair(MGR, DB, "existsMembershipInTopic(studentId, topicId)", "isMember");
        s.y += 16;
        s.alt("sinh viên không thuộc đề tài", SEC, AUDIT);
        s.ret(MGR, API, "<<exception>> ResponseStatusException(403)");
        s.open(EXH); s.call(API, EXH, "status(error, request)");
        s.open(RECORDER); s.call(EXH, RECORDER, "record(request, OBJECT_ACCESS_DENIED, reason)");
        s.open(AUDIT); s.call(RECORDER, AUDIT, "recordRejectedLog(rejectedEvent)");
        s.note(AUDIT, "REQUIRES_NEW");
        s.ret(AUDIT, RECORDER, "void"); s.close(AUDIT);
        s.ret(RECORDER, EXH, "void"); s.close(RECORDER);
        s.ret(EXH, SEC, "HTTP 403 Forbidden"); s.close(EXH);
        s.otherwise("là thành viên của đề tài");
        s.pair(MGR, DB, "findTopicByIdForUpdate(topicId)", "topic");
        s.pair(MGR, DB, "findReportByIdempotencyKey(studentId, dto.idempotencyKey)", "previousResult");
        s.note(MGR, "khóa đã xử lý: trả báo cáo cũ và dừng\n(đã dùng cho đề tài khác: 409)");
        s.y += 10;
        s.pair(MGR, DB, "findPeriodById(topic.periodId)", "period");
        s.call(MGR, MGR, "verifySubmissionWindow(topic, period)");
        s.note(MGR, "chỉ nhận khi IN_PROGRESS / UNDER_EVALUATION\nvà trước defenseDate, sai thì 409");
        s.y += 10;
        s.pair(MGR, DB, "findReportsByTopic(topicId)", "previousReports");
        s.call(MGR, MGR, "validateReportTypeAndMilestone(dto, previousReports)");
        s.note(MGR, "nộp lại: versionNo + 1, giữ bản cũ");
        s.y += 10;
        s.open(FILE); s.call(MGR, FILE, UPLOAD);
        s.note(FILE, "quét ClamAV đồng bộ\ntối đa 50 MB, fail-closed");
        s.y += 12;
        s.alt("tệp sạch và đã lưu", SEC, AUDIT);
        s.ret(FILE, MGR, "attachmentMetadata");
        s.note(MGR, "gắn ON_TIME / LATE theo đồng hồ máy chủ");
        s.y += 10;
        s.pair(MGR, REP, CREATE, "progressReport");
        s.pair(MGR, DB, "saveProgressReport(progressReport)", "savedReport");
        s.pair(MGR, DB, "saveIdempotencyRecord(studentId, dto.idempotencyKey, topicId, savedReport.reportId)", "void");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.pair(MGR, AUDIT, LOG, "auditLog");
        s.ret(MGR, API, "savedReport");
        s.ret(API, SEC, "HTTP 201 Created (ProgressReportDTO)");
        s.otherwise("mã độc / tệp sai / ClamAV lỗi");
        s.ret(FILE, MGR, "<<exception>> SecurityFileException"); s.close(FILE);
        s.ret(MGR, API, "<<exception>> SecurityFileException"); s.close(MGR);
        s.ret(API, SEC, "HTTP 422 / 503 (ErrorDTO)"); s.close(API);
        s.end();
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displaySubmissionOutcome()"); s.close(FORM);
        s.build("2_5_5a", "Sequence UC 2.5 (Thiet ke cuoi cung)");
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

    private static final String F = "ReportSubmissionForm", C = "ProgressReportApiController",
        M = "ReportTrackingManager", D = "ResearchTopicDB", SF = "SecurityFilterChain", ST = "SessionTokenStore",
        IF = "IFileSecurityAndStorageSystem", IN = "INotificationSystem", IA = "IAuditLogSystem",
        EH = "ApiExceptionHandler", SR = "SecurityIntrusionRecorder", PR = "ProgressReport", RP = "ResearchPeriod", RT = "ResearchTopic", AM = "AttachmentMetadata";

    private static final String[] REPORT_MEMBERS = {"reportId", "reportType", "phaseNumber", "versionNo",
        "progressNote", "submittedBy", "submissionStatus", "submittedAt", "attachmentFileId", "createWithDeadlineTag"};

    private void vopc1b() throws Exception {
        Vopc v = new Vopc("2_5_1b", "VOPC UC 2.5 (Giao dien he thong con)");
        int c = 740;
        v.box(F, c, 30, "submitReport", "displaySubmissionSuccess");
        v.box(M, c, 200, "submitProgressReport");
        v.box(PR, 360, 350, REPORT_MEMBERS);
        v.box(IF, 1080, 390, "uploadSecureAttachment");
        v.box(IN, 400, 690, "sendUserNotification");
        v.box(IA, 1030, 590, "recordImmutableLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, PR, "1", "0..*", true, null, v.down(M, PR, 540));
        v.dependency(M, IF, null, v.down(M, IF, 950));
        v.dependency(M, IN, null, v.elbow(M, IN, c - 15));
        v.dependency(M, IA, null, v.elbow(M, IA, c + 15));
        v.build();
    }

    private void vopc2b() throws Exception {
        Vopc v = new Vopc("2_5_2b", "VOPC UC 2.5 (Bao mat)");
        int c = 900;
        v.box(F, c, 30, "submitReport", "displaySubmissionOutcome");
        v.box(M, c, 200, "submitProgressReport", "verify");
        v.box(SF, 360, 390, "doFilterInternal");
        v.box(ST, 360, 650, "validate"); // đặt thấp để dòng chữ Community không đè lên hộp
        v.box(EH, 1040, 390, "status");
        v.box(SR, 1040, 560, "record");
        v.box(IF, 1700, 390, "uploadSecureAttachment");
        v.box(IA, 1700, 560, "recordRejectedLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.dependency(M, SF, "protected by", v.down(M, SF, 640));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 360));
        v.dependency(M, EH, "exception handled by", v.down(M, EH, 1040));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 1040));
        v.dependency(M, IF, null, new Point(v.right(M), v.middle(M)), new Point(1700, v.middle(M)),
            new Point(1700, v.of(IF).y));
        v.dependency(SR, IA, null, new Point(v.right(SR), v.middle(SR)), new Point(v.of(IA).x, v.middle(SR)));
        v.build();
    }

    private void vopc3b() throws Exception {
        Vopc v = new Vopc("2_5_3b", "VOPC UC 2.5 (Persistence va Transaction)");
        int c = 740;
        v.box(F, c, 30, "submitReport", "displaySubmissionSuccess");
        v.box(M, c, 200, "submitProgressReport", "window");
        v.box(D, 340, 360, "findTopicByIdForUpdate", "findReportByIdempotencyKey", "findPeriodById",
            "saveProgressReport", "saveIdempotencyRecord");
        v.box(RT, 120, 560, "topicId", "periodId", "supervisorId", "status");
        v.box(RP, 560, 560, "periodId", "reportDeadline", "defenseDate");
        v.box(PR, 340, 750, REPORT_MEMBERS);
        v.box(IF, 1140, 360, "uploadSecureAttachment");
        v.box(IN, 1140, 500, "sendUserNotification");
        v.box(IA, 1140, 640, "recordImmutableLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, D, "1", "1", true, null, v.down(M, D, 480));
        v.dependency(M, IF, null, v.elbow(M, IF, 760));
        v.dependency(M, IN, null, v.elbow(M, IN, 760));
        v.dependency(M, IA, null, v.elbow(M, IA, 760));
        v.association(D, RT, "1", "0..*", true, null, v.down(D, RT, 180));
        v.association(D, RP, "1", "0..*", true, null, v.down(D, RP, 500));
        v.association(D, PR, "1", "0..*", true, null, v.down(D, PR, 340));
        v.dependency(M, PR, null, v.elbow(M, PR, 690));
        v.build();
    }

    private void vopc4b() throws Exception {
        Vopc v = new Vopc("2_5_4b", "VOPC UC 2.5 (Phan tan Web API)");
        int c = 450;
        v.box(F, c, 30, "getReportForm", "submitReport#File", "displayReportForm", "displaySubmissionSuccess");
        v.box(C, c, 240, "getSubmissionContext", "postProgressReport");
        v.box(M, c, 430, "getSubmissionContext", "submitProgressReport");
        v.dependency(F, C, "HTTPS / multipart/form-data", v.down(F, C, c));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c));
        v.build();
    }

    private void vopc5b() throws Exception {
        Vopc v = new Vopc("2_5_5b", "VOPC UC 2.5 (Thiet ke cuoi cung)");
        int c = 1150;
        v.box(F, c, 30, "getReportForm", "submitReport#File", "displayReportForm", "displaySubmissionOutcome");
        v.box(C, c, 220, "getSubmissionContext", "postProgressReport");
        v.box(SF, 350, 220, "doFilterInternal");
        v.box(ST, 350, 380, "validate");
        v.box(M, c, 390, "getSubmissionContext", "submitProgressReport", "verify", "window", "validate");
        v.box(D, 900, 600, "findTopicByIdForUpdate", "findReportByIdempotencyKey", "findPeriodById",
            "existsMembershipInTopic", "findReportsByTopic", "saveProgressReport", "saveIdempotencyRecord");
        v.box(RP, 350, 820, "periodId", "reportDeadline", "defenseDate");
        v.box(RT, 700, 820, "topicId", "periodId", "supervisorId", "status");
        v.box(PR, 1370, 820, REPORT_MEMBERS);
        v.box(AM, 1370, 1090, "fileId", "storageKey", "scanStatus");
        v.box(IF, 1960, 480, "uploadSecureAttachment");
        v.box(IN, 1960, 620, "sendUserNotification");
        v.box(IA, 1960, 760, "recordImmutableLog", "recordRejectedLog");
        v.box(EH, 1960, 220, "status");
        v.box(SR, 1960, 360, "record");
        v.dependency(C, EH, "exception handled by",
            new Point(v.right(C), v.middle(EH)), new Point(v.of(EH).x, v.middle(EH)));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 1960));
        v.dependency(SR, IA, null, new Point(v.right(SR), v.middle(SR)), new Point(2340, v.middle(SR)),
            new Point(2340, v.middle(IA)), new Point(v.right(IA), v.middle(IA)));

        v.dependency(F, C, "HTTPS / multipart/form-data", v.down(F, C, c));
        v.dependency(C, SF, "protected by",
            new Point(v.of(C).x, v.middle(SF)), new Point(v.right(SF), v.middle(SF)));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 350));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c));
        v.association(M, D, "1", "1", true, null, v.down(M, D, 900));
        int trunk = v.right(M) + 40;
        for (String target : new String[] {IF, IN, IA}) {
            v.dependency(M, target, null, new Point(v.right(M), v.middle(M)), new Point(trunk, v.middle(M)),
                new Point(trunk, v.middle(target)), new Point(v.of(target).x, v.middle(target)));
        }
        v.association(D, RP, "1", "0..*", true, null,
            new Point(v.of(D).x, v.middle(D)), new Point(350, v.middle(D)), new Point(350, v.of(RP).y));
        v.association(D, RT, "1", "0..*", true, null, v.down(D, RT, 740));
        v.association(D, PR, "1", "0..*", true, null, v.down(D, PR, 1100));
        v.dependency(M, PR, null, v.down(M, PR, 1300));
        v.association(RT, PR, "1", "0..*", false, null,
            new Point(v.right(RT), v.middle(RT)), new Point(v.of(PR).x, v.middle(RT)));
        v.association(PR, AM, "1", "1", true, "reportFile", v.down(PR, AM, 1370));
        v.build();
    }
}
