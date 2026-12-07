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
 * Dựng 10 sơ đồ UC 2.16 (Đặt lịch hẹn) trong Visual Paradigm. Tham số: thư mục xuất kết quả.
 * Một mô hình lớp dùng chung; mỗi VOPC chỉ hiện các thành viên của bước tương ứng.
 */
public class Ucd216Plugin implements VPPlugin, VPPluginCommandLineSupport {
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
            System.out.println("save=" + projects.saveProjectAs(new File(out, "UC2.16-Dat-lich-hen.vpp")));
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

    private static final String F = "AppointmentBookingForm", C = "AppointmentApiController",
        M = "AppointmentCoordinator", UD = "UserDB", TD = "ResearchTopicDB", ID = "InteractionDB",
        SF = "SecurityFilterChain", ST = "SessionTokenStore", IN = "INotificationSystem", IA = "IAuditLogSystem",
        EH = "ApiExceptionHandler", SR = "SecurityIntrusionRecorder", AP = "Appointment", PF = "StaffProfile",
        AC = "Account", RT = "ResearchTopic";

    private void defineClasses() {
        String external = "Business Services::ExternalSystemInterfaces";
        String middleware = "Middleware::Security Framework";
        String persistence = "Business Services::Persistence";

        type("Presentation", F, false);
        operation(F, "viewSchedule", "+viewLecturerSchedule(lecturerId:String):void");
        operation(F, "showSchedule", "+displayLecturerSchedule():void");
        operation(F, "submit", "+submitAppointmentRequest(dto:AppointmentRequestDTO):void");
        operation(F, "pending", "+displayPendingConfirmation():void");
        operation(F, "outcome", "+displayBookingOutcome():void");

        type(middleware, SF, false);
        operation(SF, "doFilterInternal",
            "+doFilterInternal(request:HttpServletRequest, response:HttpServletResponse, chain:FilterChain):void");
        type(middleware, ST, false);
        operation(ST, "validate", "+validate(token:String):SessionContext");
        type(middleware, SR, false);
        operation(SR, "record", "+record(request:HttpServletRequest, action:String, reason:String):void");

        type("Application::Web API", C, false);
        operation(C, "getNote", "+getLecturerScheduleNote(lecturerId:String):ResponseEntity<ScheduleNoteDTO>");
        operation(C, "post", "+postAppointment(dto:AppointmentRequestDTO):ResponseEntity<AppointmentDTO>");
        type("Application::Web API", EH, false);
        operation(EH, "status", "+status(error:ResponseStatusException, request:HttpServletRequest):ResponseEntity<ErrorDTO>");

        type("Application::Student & Lecturer Activities", M, false);
        operation(M, "getNote", "+getLecturerScheduleNote(studentId:String, lecturerId:String):ScheduleNoteDTO");
        operation(M, "book", "+bookAppointment(studentId:String, dto:AppointmentRequestDTO):Appointment");
        operation(M, "filterSlots", "-filterFutureSlots(availableSlotsJson:String):List<ScheduleSlot>");
        operation(M, "validateRequest", "-validateAppointmentRequest(dto:AppointmentRequestDTO):void");
        operation(M, "verifySupervision",
            "-verifyStudentSupervision(studentId:String, topicId:String, lecturerId:String):void");

        type(persistence, UD, false);
        operation(UD, "findNote", "+findStaffScheduleNote(lecturerId:String):StaffProfile");
        operation(UD, "lock", "+findByIdForUpdate(accountId:String):Account");
        type(persistence, TD, false);
        operation(TD, "supervised", "+existsMembershipWithSupervisor(studentId:String, lecturerId:String):boolean");
        operation(TD, "findTopic", "+findTopicById(topicId:String):ResearchTopic");
        operation(TD, "member", "+existsActiveMembership(studentId:String, topicId:String):boolean");
        type(persistence, ID, false);
        operation(ID, "overlap",
            "+existsConfirmedOverlap(studentId:String, lecturerId:String, startTime:DateTime, endTime:DateTime):boolean");
        operation(ID, "pending",
            "+existsPendingOverlap(studentId:String, startTime:DateTime, endTime:DateTime):boolean");
        operation(ID, "save", "+saveAppointment(appointment:Appointment):Appointment");

        type("Business Services::Domain::Interaction", AP, false);
        attribute(AP, "appointmentId", "String");
        attribute(AP, "topicId", "String");
        attribute(AP, "studentId", "String");
        attribute(AP, "lecturerId", "String");
        attribute(AP, "startTime", "DateTime");
        attribute(AP, "endTime", "DateTime");
        attribute(AP, "meetingMode", "MeetingModeEnum");
        attribute(AP, "locationOrMeetingLink", "String");
        attribute(AP, "discussionContent", "String");
        attribute(AP, "status", "AppointmentStatusEnum");
        operation(AP, "create", "+createPendingAppointment(studentId:String, dto:AppointmentRequestDTO):Appointment");
        type("Business Services::Domain::User", PF, false);
        attribute(PF, "accountId", "String");
        attribute(PF, "generalScheduleNote", "String");
        attribute(PF, "availableSlotsJson", "String");
        operation(PF, "getNote", "+getGeneralScheduleNote():String");
        operation(PF, "getSlots", "+getAvailableSlotsJson():String");
        type("Business Services::Domain::User", AC, false);
        attribute(AC, "accountId", "String");
        attribute(AC, "fullName", "String");
        attribute(AC, "status", "AccountStatusEnum");
        type("Business Services::Domain::ResearchTopic", RT, false);
        attribute(RT, "topicId", "String");
        attribute(RT, "supervisorId", "String");

        type(external, IN, true);
        operation(IN, "send", "+sendUserNotification(recipient:Account, notification:Notification):void");
        type(external, IA, true);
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

    private static final String FORM = "Form", SEC = "Sec", TOKEN = "Token", API = "Api", MGR = "Mgr", USER = "User",
        TOPIC = "Topic", DB = "DB", APPT = "Appt", PROF = "Prof", NOTIF = "Notif", AUDIT = "Audit", EXH = "Exh",
        RECORDER = "Recorder", S = "S";

    private Seq seq(String... ids) {
        Map<String, String> names = new HashMap<>(Map.of(FORM, F, SEC, SF, TOKEN, ST, API, C, MGR, M,
            USER, UD, TOPIC, TD, DB, ID, APPT, AP, PROF, PF));
        names.put(NOTIF, IN);
        names.put(AUDIT, IA);
        names.put(EXH, EH);
        names.put(RECORDER, SR);
        Seq seq = new Seq();
        seq.actor(S);
        for (String id : ids) seq.object(id, names.get(id));
        return seq;
    }

    private static final String NOTE = "getLecturerScheduleNote(studentId, lecturerId)";
    private static final String BOOK = "bookAppointment(studentId, dto)";
    private static final String FILTER = "filterFutureSlots(availableSlotsJson)";
    private static final String VALIDATE = "validateAppointmentRequest(dto)";
    private static final String VERIFY = "verifyStudentSupervision(studentId, dto.topicId, dto.lecturerId)";
    private static final String CREATE = "createPendingAppointment(studentId, dto)";
    private static final String NOTIFY = "sendUserNotification(lecturerAccount, newAppointmentNotif)";

    private void sequence1a() throws Exception {
        Seq s = seq(FORM, MGR, PROF, APPT, NOTIF);
        s.open(FORM); s.call(S, FORM, "viewLecturerSchedule(lecturerId)");
        s.open(MGR); s.call(FORM, MGR, NOTE);
        s.pair(MGR, PROF, "getGeneralScheduleNote()", "generalScheduleNote");
        s.pair(MGR, PROF, "getAvailableSlotsJson()", "availableSlotsJson");
        s.call(MGR, MGR, FILTER);
        s.ret(MGR, FORM, "scheduleNote"); s.close(MGR);
        s.ret(FORM, S, "displayLecturerSchedule()"); s.close(FORM);
        s.y += 16;
        s.open(FORM); s.call(S, FORM, "submitAppointmentRequest(dto)");
        s.open(MGR); s.call(FORM, MGR, BOOK);
        s.call(MGR, MGR, VALIDATE);
        s.y += 10;
        s.pair(MGR, APPT, CREATE, "appointment");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.ret(MGR, FORM, "appointment"); s.close(MGR);
        s.ret(FORM, S, "displayPendingConfirmation()"); s.close(FORM);
        s.build("2_16_1a", "Sequence UC 2.16 (Giao dien he thong con)");
    }

    /** Chuỗi xử lý khi từ chối truy cập: đổi thành HTTP 403 và ghi nhật ký giao dịch riêng. */
    private void denied(Seq s, String from) {
        s.ret(MGR, from, "<<exception>> ResponseStatusException(403)");
        s.open(EXH); s.call(from, EXH, "status(error, request)");
        s.open(RECORDER); s.call(EXH, RECORDER, "record(request, OBJECT_ACCESS_DENIED, reason)");
        s.open(AUDIT); s.call(RECORDER, AUDIT, "recordRejectedLog(rejectedEvent)");
        s.note(AUDIT, "REQUIRES_NEW");
        s.ret(AUDIT, RECORDER, "void"); s.close(AUDIT);
        s.ret(RECORDER, EXH, "void"); s.close(RECORDER);
        s.ret(EXH, SEC, "HTTP 403 Forbidden"); s.close(EXH);
    }

    private void sequence2a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, MGR, EXH, RECORDER, AUDIT);
        s.open(FORM); s.call(S, FORM, "submitAppointmentRequest(dto)");
        s.open(SEC); s.call(FORM, SEC, "doFilterInternal(request, response, chain)");
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(studentId, STUDENT)");
        s.open(MGR); s.call(SEC, MGR, BOOK);
        s.note(MGR, "vai trò STUDENT, studentId lấy từ phiên");
        s.y += 10;
        s.call(MGR, MGR, VERIFY);
        s.y += 16;
        s.alt("không phải GVHD của đề tài hoặc không thuộc nhóm", SEC, AUDIT);
        s.y += 20;
        denied(s, SEC);
        s.otherwise("đúng nhóm và đúng GVHD");
        s.ret(MGR, SEC, "appointment"); s.close(MGR);
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displayBookingOutcome()"); s.close(FORM);
        s.build("2_16_2a", "Sequence UC 2.16 (Bao mat)");
    }

    /** Phần đọc lịch biểu của giảng viên, dùng chung cho 3a và 5a. */
    private void schedule(Seq s) {
        s.pair(MGR, USER, "findStaffScheduleNote(lecturerId)", "staffProfile");
        s.call(MGR, MGR, FILTER);
        s.note(MGR, "chỉ giữ khung giờ chưa kết thúc");
        s.y += 10;
    }

    private void lockAndVerify(Seq s) {
        s.pair(MGR, USER, "findByIdForUpdate(firstAccountId)", "account");
        s.pair(MGR, USER, "findByIdForUpdate(secondAccountId)", "account");
        s.note(MGR, "khóa hai tài khoản theo thứ tự mã tăng dần\nđể tránh khóa chéo");
        s.y += 10;
        s.call(MGR, MGR, VERIFY);
        s.pair(MGR, TOPIC, "findTopicById(dto.topicId)", "topic");
        s.pair(MGR, TOPIC, "existsActiveMembership(studentId, dto.topicId)", "isMember");
    }

    private void overlap(Seq s) {
        s.pair(MGR, DB, "existsConfirmedOverlap(studentId, dto.lecturerId, dto.startTime, dto.endTime)", "hasOverlap");
        s.note(MGR, "trùng thì trả 409 ngay, không kiểm tra tiếp");
        s.y += 10;
        s.pair(MGR, DB, "existsPendingOverlap(studentId, dto.startTime, dto.endTime)", "hasPendingRequest");
    }

    private void persist(Seq s) {
        s.note(MGR, "địa điểm và nội dung bắt buộc, sai thì 400");
        s.y += 10;
        s.pair(MGR, APPT, CREATE, "pendingAppointment");
        s.pair(MGR, DB, "saveAppointment(pendingAppointment)", "savedAppointment");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.note(MGR, "thông báo WEB ghi Outbox trong cùng giao dịch");
        s.y += 10;
    }

    private void sequence3a() throws Exception {
        Seq s = seq(FORM, MGR, USER, TOPIC, DB, APPT, NOTIF);
        s.alt("xem lịch biểu giảng viên", S, NOTIF);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "viewLecturerSchedule(lecturerId)");
        s.open(MGR); s.call(FORM, MGR, NOTE);
        s.pair(MGR, TOPIC, "existsMembershipWithSupervisor(studentId, lecturerId)", "isSupervised");
        schedule(s);
        s.ret(MGR, FORM, "scheduleNote"); s.close(MGR);
        s.ret(FORM, S, "displayLecturerSchedule()"); s.close(FORM);
        s.otherwise("gửi yêu cầu đặt lịch");
        s.open(FORM); s.call(S, FORM, "submitAppointmentRequest(dto)");
        s.open(MGR); s.call(FORM, MGR, BOOK);
        s.note(MGR, "@Transactional (REQUIRED)");
        s.y += 10;
        s.call(MGR, MGR, VALIDATE);
        s.y += 10;
        lockAndVerify(s);
        overlap(s);
        persist(s);
        s.ret(MGR, FORM, "savedAppointment"); s.close(MGR);
        s.ret(FORM, S, "displayPendingConfirmation()"); s.close(FORM);
        s.end();
        s.build("2_16_3a", "Sequence UC 2.16 (Persistence va Transaction)");
    }

    private void sequence4a() throws Exception {
        Seq s = seq(FORM, API, MGR);
        s.open(FORM); s.call(S, FORM, "viewLecturerSchedule(lecturerId)");
        s.open(API); s.call(FORM, API, "GET /api/lecturers/{lecturerId}/schedule-note (Cookie)");
        s.pair(API, MGR, NOTE, "scheduleNote");
        s.ret(API, FORM, "HTTP 200 OK (ScheduleNoteDTO)"); s.close(API);
        s.ret(FORM, S, "displayLecturerSchedule()"); s.close(FORM);
        s.y += 16;
        s.open(FORM); s.call(S, FORM, "submitAppointmentRequest(dto)");
        s.open(API); s.call(FORM, API, "POST /api/appointments (AppointmentRequestDTO + Cookie + CSRF)");
        s.pair(API, MGR, BOOK, "appointment");
        s.ret(API, FORM, "HTTP 201 Created (AppointmentDTO)"); s.close(API);
        s.ret(FORM, S, "displayPendingConfirmation()"); s.close(FORM);
        s.build("2_16_4a", "Sequence UC 2.16 (Phan tan Web API)");
    }

    /** Mẫu yêu cầu được bảo vệ: gửi HTTP, xác thực phiên, chuyển tới controller. */
    private void request(Seq s, String http, String handler) {
        s.open(SEC); s.call(FORM, SEC, http);
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(studentId, STUDENT)");
        s.open(API); s.call(SEC, API, handler);
    }

    private void respond(Seq s, String http) {
        s.ret(API, SEC, http); s.close(API);
        s.ret(SEC, FORM, "response"); s.close(SEC);
    }

    private void sequence5a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, API, MGR, USER, TOPIC, DB, APPT, NOTIF, EXH, RECORDER, AUDIT);
        s.alt("xem lịch biểu giảng viên", S, AUDIT);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "viewLecturerSchedule(lecturerId)");
        request(s, "GET /api/lecturers/{lecturerId}/schedule-note (Cookie)", "getLecturerScheduleNote(lecturerId)");
        s.open(MGR); s.call(API, MGR, NOTE);
        s.pair(MGR, TOPIC, "existsMembershipWithSupervisor(studentId, lecturerId)", "isSupervised");
        s.note(MGR, "sai: 403 và ghi nhật ký như nhánh đặt lịch");
        s.y += 10;
        schedule(s);
        s.ret(MGR, API, "scheduleNote"); s.close(MGR);
        respond(s, "HTTP 200 OK (ScheduleNoteDTO)");
        s.ret(FORM, S, "displayLecturerSchedule()"); s.close(FORM);

        s.otherwise("gửi yêu cầu đặt lịch");
        s.open(FORM); s.call(S, FORM, "submitAppointmentRequest(dto)");
        request(s, "POST /api/appointments (AppointmentRequestDTO + Cookie + CSRF)", "postAppointment(dto)");
        s.open(MGR); s.call(API, MGR, BOOK);
        s.note(MGR, "@Transactional (REQUIRED)");
        s.y += 10;
        s.call(MGR, MGR, VALIDATE);
        s.note(MGR, "giờ bắt đầu ở tương lai, kết thúc sau bắt đầu,\nhình thức ONLINE / OFFLINE, sai thì 400");
        s.y += 10;
        lockAndVerify(s);
        s.y += 16;
        s.alt("không phải GVHD của đề tài hoặc không thuộc nhóm", SEC, AUDIT);
        s.y += 20;
        denied(s, API);
        s.otherwise("đúng nhóm và đúng GVHD");
        overlap(s);
        s.y += 16;
        s.alt("trùng lịch CONFIRMED hoặc yêu cầu PENDING của sinh viên", SEC, NOTIF);
        s.y += 20;
        s.ret(MGR, API, "<<exception>> ResponseStatusException(409)");
        s.ret(API, SEC, "HTTP 409 Conflict");
        s.otherwise("khung giờ còn trống");
        persist(s);
        s.ret(MGR, API, "savedAppointment"); s.close(MGR);
        s.ret(API, SEC, "HTTP 201 Created (AppointmentDTO)"); s.close(API);
        s.end();
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.y += 16;
        s.alt("HTTP 201", S, FORM);
        s.y += 20;
        s.ret(FORM, S, "displayPendingConfirmation()");
        s.otherwise("400, 403 hoặc 409");
        s.ret(FORM, S, "displayBookingOutcome()"); s.close(FORM);
        s.end();
        s.end();
        s.build("2_16_5a", "Sequence UC 2.16 (Thiet ke cuoi cung)");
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

    private static final String[] APPT_MEMBERS = {"appointmentId", "topicId", "studentId", "lecturerId", "startTime",
        "endTime", "meetingMode", "locationOrMeetingLink", "discussionContent", "status", "create"};
    private static final String[] PROFILE_MEMBERS = {"accountId", "generalScheduleNote", "availableSlotsJson"};

    private void vopc1b() throws Exception {
        Vopc v = new Vopc("2_16_1b", "VOPC UC 2.16 (Giao dien he thong con)");
        int c = 700;
        v.box(F, c, 30, "viewSchedule", "showSchedule", "submit", "pending");
        v.box(M, c, 210, "getNote", "book", "filterSlots", "validateRequest");
        v.box(PF, 250, 420, "accountId", "generalScheduleNote", "availableSlotsJson", "getNote", "getSlots");
        v.box(AP, c, 420, APPT_MEMBERS);
        v.box(IN, 1250, 420, "send");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, PF, "1", "0..1", true, null,
            new Point(v.of(M).x, v.middle(M)), new Point(250, v.middle(M)), new Point(250, v.of(PF).y));
        v.association(M, AP, "1", "0..*", true, null, v.down(M, AP, c));
        v.dependency(M, IN, null,
            new Point(v.right(M), v.middle(M)), new Point(1250, v.middle(M)), new Point(1250, v.of(IN).y));
        v.build();
    }

    private void vopc2b() throws Exception {
        Vopc v = new Vopc("2_16_2b", "VOPC UC 2.16 (Bao mat)");
        int c = 900;
        v.box(F, c, 30, "submit", "outcome");
        v.box(M, c, 200, "book", "verifySupervision");
        v.box(SF, 420, 390, "doFilterInternal");
        v.box(ST, 420, 650, "validate"); // đặt thấp để dòng chữ Community không đè lên hộp
        v.box(EH, 1200, 390, "status");
        v.box(SR, 1200, 560, "record");
        v.box(IA, 1750, 560, "recordRejectedLog");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.dependency(M, SF, "protected by",
            new Point(v.of(M).x, v.middle(M)), new Point(420, v.middle(M)), new Point(420, v.of(SF).y));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 420));
        v.dependency(M, EH, "exception handled by",
            new Point(v.right(M), v.middle(M)), new Point(1200, v.middle(M)), new Point(1200, v.of(EH).y));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 1200));
        v.dependency(SR, IA, null, new Point(v.right(SR), v.middle(SR)), new Point(v.of(IA).x, v.middle(SR)));
        v.build();
    }

    private void vopc3b() throws Exception {
        Vopc v = new Vopc("2_16_3b", "VOPC UC 2.16 (Persistence va Transaction)");
        int c = 900;
        v.box(F, c, 30, "viewSchedule", "showSchedule", "submit", "pending");
        v.box(M, c, 210, "getNote", "book", "filterSlots", "validateRequest", "verifySupervision");
        v.box(UD, 350, 450, "findNote", "lock");
        v.box(TD, c, 450, "supervised", "findTopic", "member");
        v.box(ID, 1550, 450, "overlap", "pending", "save");
        v.box(PF, 170, 640, PROFILE_MEMBERS);
        v.box(AC, 470, 640, "accountId", "fullName", "status");
        v.box(RT, c, 640, "topicId", "supervisorId");
        v.box(AP, 1550, 640, APPT_MEMBERS);
        v.box(IN, 2200, 210, "send");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, UD, "1", "1", true, null,
            new Point(v.of(M).x, v.middle(M)), new Point(350, v.middle(M)), new Point(350, v.of(UD).y));
        v.association(M, TD, "1", "1", true, null, v.down(M, TD, c));
        v.association(M, ID, "1", "1", true, null,
            new Point(v.right(M), v.middle(M) + 20), new Point(1550, v.middle(M) + 20), new Point(1550, v.of(ID).y));
        v.dependency(M, IN, null,
            new Point(v.right(M), v.middle(M) - 20), new Point(v.of(IN).x, v.middle(M) - 20));
        v.association(UD, PF, "1", "0..*", true, null, v.down(UD, PF, 260));
        v.association(UD, AC, "1", "0..*", true, null, v.down(UD, AC, 440));
        v.association(TD, RT, "1", "0..*", true, null, v.down(TD, RT, c));
        v.association(ID, AP, "1", "0..*", true, null, v.down(ID, AP, 1550));
        v.dependency(M, AP, null, new Point(v.right(M), v.bottom(M) - 8), new Point(1180, v.bottom(M) - 8),
            new Point(1180, v.middle(AP)), new Point(v.of(AP).x, v.middle(AP)));
        v.build();
    }

    private void vopc4b() throws Exception {
        Vopc v = new Vopc("2_16_4b", "VOPC UC 2.16 (Phan tan Web API)");
        int c = 700;
        v.box(F, c, 30, "viewSchedule", "showSchedule", "submit", "pending");
        v.box(C, c, 220, "getNote", "post");
        v.box(M, c - 320, 400, "getNote", "book");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c - 160));
        v.build();
    }

    private void vopc5b() throws Exception {
        Vopc v = new Vopc("2_16_5b", "VOPC UC 2.16 (Thiet ke cuoi cung)");
        int c = 1150;
        v.box(F, c, 30, "viewSchedule", "showSchedule", "submit", "pending", "outcome");
        v.box(C, c, 270, "getNote", "post");
        v.box(SF, 330, 270, "doFilterInternal");
        v.box(ST, 330, 440, "validate");
        v.box(M, c, 440, "getNote", "book", "filterSlots", "validateRequest", "verifySupervision");
        v.box(UD, 600, 700, "findNote", "lock");
        v.box(TD, c, 700, "supervised", "findTopic", "member");
        v.box(ID, 1850, 700, "overlap", "pending", "save");
        v.box(PF, 420, 900, PROFILE_MEMBERS);
        v.box(AC, 720, 900, "accountId", "fullName", "status");
        v.box(RT, c, 900, "topicId", "supervisorId");
        v.box(AP, 1850, 900, APPT_MEMBERS);
        v.box(EH, 2550, 270, "status");
        v.box(SR, 2550, 420, "record");
        v.box(IA, 2550, 570, "recordRejectedLog");
        v.box(IN, 2550, 700, "send");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.dependency(C, SF, "protected by",
            new Point(v.of(C).x, v.middle(SF)), new Point(v.right(SF), v.middle(SF)));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 330));
        v.dependency(C, EH, "exception handled by",
            new Point(v.right(C), v.middle(EH)), new Point(v.of(EH).x, v.middle(EH)));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 2550));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c));
        v.dependency(SR, IA, null, v.down(SR, IA, 2550));
        v.association(M, UD, "1", "1", true, null,
            new Point(v.of(M).x, v.middle(M)), new Point(600, v.middle(M)), new Point(600, v.of(UD).y));
        v.association(M, TD, "1", "1", true, null, v.down(M, TD, c));
        v.association(M, ID, "1", "1", true, null,
            new Point(v.right(M), v.middle(M) + 20), new Point(1850, v.middle(M) + 20), new Point(1850, v.of(ID).y));
        v.dependency(M, IN, null, new Point(v.right(M), v.middle(M) - 20), new Point(2200, v.middle(M) - 20),
            new Point(2200, v.middle(IN)), new Point(v.of(IN).x, v.middle(IN)));
        v.association(UD, PF, "1", "0..*", true, null, v.down(UD, PF, 510));
        v.association(UD, AC, "1", "0..*", true, null, v.down(UD, AC, 690));
        v.association(TD, RT, "1", "0..*", true, null, v.down(TD, RT, c));
        v.association(ID, AP, "1", "0..*", true, null, v.down(ID, AP, 1850));
        v.dependency(M, AP, null, new Point(v.right(M), v.bottom(M) - 8), new Point(1480, v.bottom(M) - 8),
            new Point(1480, v.middle(AP)), new Point(v.of(AP).x, v.middle(AP)));
        v.build();
    }
}
