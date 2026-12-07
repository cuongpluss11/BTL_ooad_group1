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
 * Dựng 10 sơ đồ UC 2.18 (Quản lý lịch hẹn) trong Visual Paradigm. Tham số: thư mục xuất kết quả.
 * Một mô hình lớp dùng chung; mỗi VOPC chỉ hiện các thành viên của bước tương ứng.
 */
public class Ucd218Plugin implements VPPlugin, VPPluginCommandLineSupport {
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
            System.out.println("save=" + projects.saveProjectAs(new File(out, "UC2.18-Quan-ly-lich-hen.vpp")));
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

    private static final String F = "AppointmentManagementForm", C = "AppointmentApiController",
        M = "AppointmentCoordinator", UD = "UserDB", ID = "InteractionDB", SF = "SecurityFilterChain",
        ST = "SessionTokenStore", IJ = "IBackgroundJobSchedulerSystem", IN = "INotificationSystem",
        IA = "IAuditLogSystem", EH = "ApiExceptionHandler", SR = "SecurityIntrusionRecorder", AP = "Appointment",
        AC = "Account";

    private void defineClasses() {
        String external = "Business Services::ExternalSystemInterfaces";
        String middleware = "Middleware::Security Framework";
        String persistence = "Business Services::Persistence";

        type("Presentation", F, false);
        operation(F, "view", "+viewPendingAppointments():void");
        operation(F, "showList", "+displayAppointmentList():void");
        operation(F, "confirm", "+confirmAppointment(appointmentId:String):void");
        operation(F, "reject", "+rejectAppointment(appointmentId:String, reason:String):void");
        operation(F, "cancel", "+cancelAppointment(appointmentId:String, reason:String):void");
        operation(F, "decide", "+decideAppointment(appointmentId:String, action:AppointmentActionEnum, reason:String):void");
        operation(F, "outcome", "+displayOutcome():void");

        type(middleware, SF, false);
        operation(SF, "doFilterInternal",
            "+doFilterInternal(request:HttpServletRequest, response:HttpServletResponse, chain:FilterChain):void");
        type(middleware, ST, false);
        operation(ST, "validate", "+validate(token:String):SessionContext");
        type(middleware, SR, false);
        operation(SR, "record", "+record(request:HttpServletRequest, action:String, reason:String):void");

        type("Application::Web API", C, false);
        operation(C, "getPending", "+getPendingAppointments():ResponseEntity<List<AppointmentDTO>>");
        operation(C, "postConfirm", "+postConfirm(appointmentId:String):ResponseEntity<AppointmentDTO>");
        operation(C, "postReject", "+postReject(appointmentId:String, req:RejectReasonDTO):ResponseEntity<AppointmentDTO>");
        operation(C, "postCancel", "+postCancel(appointmentId:String, req:CancelReasonDTO):ResponseEntity<AppointmentDTO>");
        type("Application::Web API", EH, false);
        operation(EH, "status", "+status(error:ResponseStatusException, request:HttpServletRequest):ResponseEntity<ErrorDTO>");

        type("Application::Student & Lecturer Activities", M, false);
        operation(M, "getPending", "+getPendingAppointments(lecturerId:String):List<Appointment>");
        operation(M, "confirm", "+confirmAppointment(lecturerId:String, appointmentId:String):Appointment");
        operation(M, "reject", "+rejectAppointment(lecturerId:String, appointmentId:String, reason:String):Appointment");
        operation(M, "cancel", "+cancelAppointment(actorId:String, appointmentId:String, reason:String):Appointment");

        type(persistence, UD, false);
        operation(UD, "lock", "+findByIdForUpdate(accountId:String):Account");
        type(persistence, ID, false);
        operation(ID, "list",
            "+findAppointmentsByLecturerAndStatus(lecturerId:String, status:AppointmentStatusEnum):List<Appointment>");
        operation(ID, "find", "+findAppointmentById(appointmentId:String):Appointment");
        operation(ID, "findLocked", "+findAppointmentByIdForUpdate(appointmentId:String):Appointment");
        operation(ID, "overlap",
            "+existsConfirmedOverlap(studentId:String, lecturerId:String, startTime:DateTime, endTime:DateTime):boolean");
        operation(ID, "save", "+saveAppointment(appointment:Appointment):Appointment");

        type("Business Services::Domain::Interaction", AP, false);
        attribute(AP, "appointmentId", "String");
        attribute(AP, "topicId", "String");
        attribute(AP, "studentId", "String");
        attribute(AP, "lecturerId", "String");
        attribute(AP, "startTime", "DateTime");
        attribute(AP, "endTime", "DateTime");
        attribute(AP, "status", "AppointmentStatusEnum");
        attribute(AP, "rejectionReason", "String");
        attribute(AP, "scheduleVersion", "long");
        operation(AP, "markConfirmed", "+markConfirmed():Appointment");
        operation(AP, "markClosed", "+markRejectedOrCancelled(reason:String):Appointment");
        type("Business Services::Domain::User", AC, false);
        attribute(AC, "accountId", "String");
        attribute(AC, "fullName", "String");
        attribute(AC, "status", "AccountStatusEnum");

        type(external, IJ, true);
        operation(IJ, "schedule", "+scheduleAppointmentReminder(appointment:Appointment):void");
        operation(IJ, "cancel", "+cancelAppointmentReminder(appointment:Appointment):void");
        type(external, IN, true);
        operation(IN, "send", "+sendUserNotification(recipient:Account, notification:Notification):void");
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

    private static final String FORM = "Form", SEC = "Sec", TOKEN = "Token", API = "Api", MGR = "Mgr", USER = "User",
        DB = "DB", APPT = "Appt", SCHED = "Sched", NOTIF = "Notif", AUDIT = "Audit", EXH = "Exh",
        RECORDER = "Recorder", S = "S";

    private Seq seq(String... ids) {
        Map<String, String> names = new HashMap<>(Map.of(FORM, F, SEC, SF, TOKEN, ST, API, C, MGR, M,
            USER, UD, DB, ID, APPT, AP, SCHED, IJ, NOTIF, IN));
        names.put(AUDIT, IA);
        names.put(EXH, EH);
        names.put(RECORDER, SR);
        Seq seq = new Seq();
        seq.actor(S);
        for (String id : ids) seq.object(id, names.get(id));
        return seq;
    }

    private static final String PENDING = "getPendingAppointments(lecturerId)";
    private static final String CONFIRM = "confirmAppointment(lecturerId, appointmentId)";
    private static final String REJECT = "rejectAppointment(lecturerId, appointmentId, reason)";
    private static final String CANCEL = "cancelAppointment(lecturerId, appointmentId, reason)";
    private static final String SCHEDULE = "scheduleAppointmentReminder(confirmedAppointment)";
    private static final String UNSCHEDULE = "cancelAppointmentReminder(cancelledAppointment)";
    private static final String NOTIFY = "sendUserNotification(studentAccount, decisionNotif)";
    private static final String CLOSE = "markRejectedOrCancelled(reason)";

    private void sequence1a() throws Exception {
        Seq s = seq(FORM, MGR, APPT, SCHED, NOTIF);
        s.open(FORM); s.call(S, FORM, "viewPendingAppointments()");
        s.pair(FORM, MGR, PENDING, "appointments");
        s.ret(FORM, S, "displayAppointmentList()"); s.close(FORM);
        s.y += 30;
        s.alt("xác nhận", S, NOTIF);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "confirmAppointment(appointmentId)");
        s.open(MGR); s.call(FORM, MGR, CONFIRM);
        s.pair(MGR, APPT, "markConfirmed()", "confirmedAppointment");
        s.pair(MGR, SCHED, SCHEDULE, "void");
        s.note(SCHED, "nhắc trước giờ hẹn 30 phút");
        s.y += 10;
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.ret(MGR, FORM, "confirmedAppointment"); s.close(MGR);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.otherwise("từ chối (bắt buộc lý do)");
        s.open(FORM); s.call(S, FORM, "rejectAppointment(appointmentId, reason)");
        s.open(MGR); s.call(FORM, MGR, REJECT);
        s.pair(MGR, APPT, CLOSE, "rejectedAppointment");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.ret(MGR, FORM, "rejectedAppointment"); s.close(MGR);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.otherwise("hủy lịch đã xác nhận (bắt buộc lý do)");
        s.open(FORM); s.call(S, FORM, "cancelAppointment(appointmentId, reason)");
        s.open(MGR); s.call(FORM, MGR, CANCEL);
        s.pair(MGR, APPT, CLOSE, "cancelledAppointment");
        s.pair(MGR, SCHED, UNSCHEDULE, "void");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.ret(MGR, FORM, "cancelledAppointment"); s.close(MGR);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.end();
        s.build("2_18_1a", "Sequence UC 2.18 (Giao dien he thong con)");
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
        s.open(FORM); s.call(S, FORM, "confirmAppointment(appointmentId)");
        s.open(SEC); s.call(FORM, SEC, "doFilterInternal(request, response, chain)");
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(lecturerId, LECTURER)");
        s.open(MGR); s.call(SEC, MGR, CONFIRM);
        s.note(MGR, "vai trò LECTURER, lecturerId lấy từ phiên;\ntừ chối và hủy kiểm tra quyền giống hệt");
        s.y += 30;
        s.alt("không phải giảng viên của lịch hẹn", SEC, AUDIT);
        s.y += 20;
        denied(s, SEC);
        s.otherwise("đúng giảng viên của lịch hẹn");
        s.ret(MGR, SEC, "confirmedAppointment"); s.close(MGR);
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.build("2_18_2a", "Sequence UC 2.18 (Bao mat)");
    }

    private void list(Seq s) {
        s.pair(MGR, DB, "findAppointmentsByLecturerAndStatus(lecturerId, ANY)", "appointments");
        s.note(MGR, "ANY: mọi trạng thái, mới nhất trước,\ntối đa 100 lịch");
        s.y += 16;
    }

    /** Đọc người tham gia trước khi khóa, dùng để kiểm tra quyền. */
    private void findParticipants(Seq s) {
        s.pair(MGR, DB, "findAppointmentById(appointmentId)", "appointment");
        s.note(MGR, "không có lịch hẹn thì 404");
        s.y += 10;
    }

    private void lockRows(Seq s) {
        s.pair(MGR, USER, "findByIdForUpdate(firstAccountId)", "account");
        s.pair(MGR, USER, "findByIdForUpdate(secondAccountId)", "account");
        s.note(MGR, "khóa tài khoản sinh viên và giảng viên\ntheo thứ tự mã tăng dần");
        s.y += 16;
        s.pair(MGR, DB, "findAppointmentByIdForUpdate(appointmentId)", "lockedAppointment");
    }

    /** Phần riêng của từng thao tác, chạy sau khi đã khóa và kiểm tra giờ hẹn. */
    private void act(Seq s, String left) {
        s.y += 16;
        s.alt("xác nhận (đang PENDING)", left, SCHED);
        s.y += 20;
        s.pair(MGR, DB, "existsConfirmedOverlap(studentId, lecturerId, startTime, endTime)", "hasOverlap");
        s.note(MGR, "trùng thì trả 409, không chạy tiếp");
        s.y += 10;
        s.pair(MGR, APPT, "markConfirmed()", "confirmedAppointment");
        s.pair(MGR, SCHED, SCHEDULE, "void");
        s.note(SCHED, "nhắc trước giờ hẹn 30 phút");
        s.y += 10;
        s.otherwise("từ chối (đang PENDING)");
        s.note(MGR, "lý do trống hoặc quá 1000 ký tự thì 400");
        s.y += 10;
        s.pair(MGR, APPT, CLOSE, "rejectedAppointment");
        s.otherwise("hủy (đang CONFIRMED)");
        s.note(MGR, "lý do trống hoặc quá 1000 ký tự thì 400");
        s.y += 10;
        s.pair(MGR, APPT, CLOSE, "cancelledAppointment");
        s.pair(MGR, SCHED, UNSCHEDULE, "void");
        s.end();
        s.y += 16;
    }

    private void finish(Seq s) {
        s.pair(MGR, DB, "saveAppointment(updatedAppointment)", "savedAppointment");
        s.pair(MGR, NOTIF, NOTIFY, "void");
        s.note(MGR, "thông báo WEB và email ghi Outbox\ntrong cùng giao dịch");
        s.y += 16;
        s.pair(MGR, AUDIT, "recordImmutableLog(appointmentDecisionEvent)", "auditLog");
    }

    private void sequence3a() throws Exception {
        Seq s = seq(FORM, MGR, USER, DB, APPT, SCHED, NOTIF, AUDIT);
        s.alt("xem lịch hẹn", S, AUDIT);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "viewPendingAppointments()");
        s.open(MGR); s.call(FORM, MGR, PENDING);
        list(s);
        s.ret(MGR, FORM, "appointments"); s.close(MGR);
        s.ret(FORM, S, "displayAppointmentList()"); s.close(FORM);
        s.otherwise("xử lý một lịch hẹn");
        s.alt("xác nhận", S, MGR);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "confirmAppointment(appointmentId)");
        s.open(MGR); s.call(FORM, MGR, CONFIRM);
        s.otherwise("từ chối");
        s.call(S, FORM, "rejectAppointment(appointmentId, reason)");
        s.call(FORM, MGR, REJECT);
        s.otherwise("hủy");
        s.call(S, FORM, "cancelAppointment(appointmentId, reason)");
        s.call(FORM, MGR, CANCEL);
        s.end();
        s.y += 20;
        s.note(MGR, "@Transactional (REQUIRED)");
        s.y += 10;
        findParticipants(s);
        lockRows(s);
        s.note(MGR, "sai trạng thái thì 409; giờ hẹn đã qua thì 409\nkhi xác nhận hoặc hủy (từ chối vẫn được)");
        s.y += 16;
        act(s, MGR);
        finish(s);
        s.ret(MGR, FORM, "savedAppointment"); s.close(MGR);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.end();
        s.build("2_18_3a", "Sequence UC 2.18 (Persistence va Transaction)");
    }

    private void sequence4a() throws Exception {
        Seq s = seq(FORM, API, MGR);
        s.open(FORM); s.call(S, FORM, "viewPendingAppointments()");
        s.open(API); s.call(FORM, API, "GET /api/appointments/pending (Cookie)");
        s.pair(API, MGR, PENDING, "appointments");
        s.ret(API, FORM, "HTTP 200 OK (List<AppointmentDTO>)"); s.close(API);
        s.ret(FORM, S, "displayAppointmentList()"); s.close(FORM);
        s.y += 30;
        s.alt("xác nhận", S, MGR);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "confirmAppointment(appointmentId)");
        s.open(API); s.call(FORM, API, "POST /api/appointments/{id}/confirm (Cookie + CSRF)");
        s.pair(API, MGR, CONFIRM, "appointment");
        s.ret(API, FORM, "HTTP 200 OK (AppointmentDTO)"); s.close(API);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.otherwise("từ chối");
        s.open(FORM); s.call(S, FORM, "rejectAppointment(appointmentId, reason)");
        s.open(API); s.call(FORM, API, "POST /api/appointments/{id}/reject (RejectReasonDTO + Cookie + CSRF)");
        s.pair(API, MGR, REJECT, "appointment");
        s.ret(API, FORM, "HTTP 200 OK (AppointmentDTO)"); s.close(API);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.otherwise("hủy");
        s.open(FORM); s.call(S, FORM, "cancelAppointment(appointmentId, reason)");
        s.open(API); s.call(FORM, API, "POST /api/appointments/{id}/cancel (CancelReasonDTO + Cookie + CSRF)");
        s.pair(API, MGR, CANCEL, "appointment");
        s.ret(API, FORM, "HTTP 200 OK (AppointmentDTO)"); s.close(API);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.end();
        s.build("2_18_4a", "Sequence UC 2.18 (Phan tan Web API)");
    }

    /** Mẫu yêu cầu được bảo vệ: gửi HTTP, xác thực phiên. */
    private void request(Seq s, String http) {
        s.open(SEC); s.call(FORM, SEC, http);
        s.pair(SEC, TOKEN, "validate(opaqueToken)", "sessionContext(lecturerId, LECTURER)");
    }

    private void sequence5a() throws Exception {
        Seq s = seq(FORM, SEC, TOKEN, API, MGR, USER, DB, APPT, SCHED, NOTIF, AUDIT, EXH, RECORDER);
        s.alt("xem lịch hẹn", S, RECORDER);
        s.y += 20;
        s.open(FORM); s.call(S, FORM, "viewPendingAppointments()");
        request(s, "GET /api/appointments/pending (Cookie)");
        s.open(API); s.call(SEC, API, "getPendingAppointments()");
        s.open(MGR); s.call(API, MGR, PENDING);
        list(s);
        s.ret(MGR, API, "appointments"); s.close(MGR);
        s.ret(API, SEC, "HTTP 200 OK (List<AppointmentDTO>)"); s.close(API);
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displayAppointmentList()"); s.close(FORM);

        s.otherwise("xử lý một lịch hẹn");
        s.open(FORM); s.call(S, FORM, "decideAppointment(appointmentId, action, reason)");
        request(s, "POST /api/appointments/{id}/{action} (lý do + Cookie + CSRF)");
        s.y += 16;
        s.alt("action = confirm", SEC, MGR);
        s.y += 20;
        s.open(API); s.call(SEC, API, "postConfirm(appointmentId)");
        s.open(MGR); s.call(API, MGR, CONFIRM);
        s.otherwise("action = reject");
        s.call(SEC, API, "postReject(appointmentId, req)");
        s.call(API, MGR, "rejectAppointment(lecturerId, appointmentId, req.reason)");
        s.otherwise("action = cancel");
        s.call(SEC, API, "postCancel(appointmentId, req)");
        s.call(API, MGR, "cancelAppointment(lecturerId, appointmentId, req.reason)");
        s.end();
        s.y += 20;
        s.note(MGR, "@Transactional (REQUIRED)");
        s.y += 10;
        findParticipants(s);
        s.y += 16;
        s.alt("không phải giảng viên của lịch hẹn", SEC, RECORDER);
        s.y += 20;
        denied(s, API);
        s.otherwise("đúng giảng viên của lịch hẹn");
        lockRows(s);
        s.y += 16;
        s.alt("sai trạng thái, hoặc đã qua giờ khi xác nhận/hủy", SEC, AUDIT);
        s.y += 20;
        s.ret(MGR, API, "<<exception>> ResponseStatusException(409)");
        s.ret(API, SEC, "HTTP 409 Conflict");
        s.otherwise("được phép chuyển trạng thái");
        act(s, MGR);
        finish(s);
        s.ret(MGR, API, "savedAppointment"); s.close(MGR);
        s.ret(API, SEC, "HTTP 200 OK (AppointmentDTO)"); s.close(API);
        s.end();
        s.end();
        s.ret(SEC, FORM, "response"); s.close(SEC);
        s.ret(FORM, S, "displayOutcome()"); s.close(FORM);
        s.end();
        s.build("2_18_5a", "Sequence UC 2.18 (Thiet ke cuoi cung)");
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
        "endTime", "status", "rejectionReason", "scheduleVersion", "markConfirmed", "markClosed"};

    private void vopc1b() throws Exception {
        Vopc v = new Vopc("2_18_1b", "VOPC UC 2.18 (Giao dien he thong con)");
        int c = 900;
        v.box(F, c, 30, "view", "showList", "confirm", "reject", "cancel", "outcome");
        v.box(M, c, 280, "getPending", "confirm", "reject", "cancel");
        v.box(IJ, 300, 520, "schedule", "cancel");
        v.box(AP, c, 520, APPT_MEMBERS);
        v.box(IN, 1550, 520, "send");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.dependency(M, IJ, null,
            new Point(v.of(M).x, v.middle(M)), new Point(300, v.middle(M)), new Point(300, v.of(IJ).y));
        v.association(M, AP, "1", "0..*", true, null, v.down(M, AP, c));
        v.dependency(M, IN, null,
            new Point(v.right(M), v.middle(M)), new Point(1550, v.middle(M)), new Point(1550, v.of(IN).y));
        v.build();
    }

    private void vopc2b() throws Exception {
        Vopc v = new Vopc("2_18_2b", "VOPC UC 2.18 (Bao mat)");
        int c = 900;
        v.box(F, c, 30, "confirm", "outcome");
        v.box(M, c, 200, "confirm");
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

    /** Ba phụ thuộc đi ra bên phải coordinator, mỗi đường một rãnh riêng để không cắt nhau. */
    private void services(Vopc v, int channel) throws Exception {
        v.dependency(M, IA, null, new Point(v.right(M), v.middle(M) - 30), new Point(channel + 100, v.middle(M) - 30),
            new Point(channel + 100, v.middle(IA)), new Point(v.of(IA).x, v.middle(IA)));
        v.dependency(M, IJ, null, new Point(v.right(M), v.middle(M)), new Point(channel + 50, v.middle(M)),
            new Point(channel + 50, v.middle(IJ)), new Point(v.of(IJ).x, v.middle(IJ)));
        v.dependency(M, IN, null, new Point(v.right(M), v.middle(M) + 30), new Point(channel, v.middle(M) + 30),
            new Point(channel, v.middle(IN)), new Point(v.of(IN).x, v.middle(IN)));
    }

    private void vopc3b() throws Exception {
        Vopc v = new Vopc("2_18_3b", "VOPC UC 2.18 (Persistence va Transaction)");
        int c = 900;
        v.box(F, c, 30, "view", "showList", "confirm", "reject", "cancel", "outcome");
        v.box(M, c, 280, "getPending", "confirm", "reject", "cancel");
        v.box(UD, 250, 540, "lock");
        v.box(ID, c, 540, "list", "find", "findLocked", "overlap", "save");
        v.box(AC, 250, 800, "accountId", "fullName", "status");
        v.box(AP, c, 800, APPT_MEMBERS);
        v.box(IA, 2100, 360, "recordImmutableLog");
        v.box(IJ, 2100, 510, "schedule", "cancel");
        v.box(IN, 2100, 670, "send");
        v.association(F, M, "1", "1", true, null, v.down(F, M, c));
        v.association(M, UD, "1", "1", true, null,
            new Point(v.of(M).x, v.middle(M)), new Point(250, v.middle(M)), new Point(250, v.of(UD).y));
        v.association(M, ID, "1", "1", true, null, v.down(M, ID, c));
        services(v, 1650);
        v.association(UD, AC, "1", "0..*", true, null, v.down(UD, AC, 250));
        v.association(ID, AP, "1", "0..*", true, null, v.down(ID, AP, c));
        v.dependency(M, AP, null, new Point(v.right(M), v.bottom(M) - 8), new Point(1520, v.bottom(M) - 8),
            new Point(1520, v.middle(AP)), new Point(v.right(AP), v.middle(AP)));
        v.build();
    }

    private void vopc4b() throws Exception {
        Vopc v = new Vopc("2_18_4b", "VOPC UC 2.18 (Phan tan Web API)");
        int c = 700;
        v.box(F, c, 30, "view", "showList", "confirm", "reject", "cancel", "outcome");
        v.box(C, c, 280, "getPending", "postConfirm", "postReject", "postCancel");
        v.box(M, c - 320, 500, "getPending", "confirm", "reject", "cancel");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c - 160));
        v.build();
    }

    private void vopc5b() throws Exception {
        Vopc v = new Vopc("2_18_5b", "VOPC UC 2.18 (Thiet ke cuoi cung)");
        int c = 1150;
        v.box(F, c, 30, "view", "showList", "decide", "outcome");
        v.box(C, c, 270, "getPending", "postConfirm", "postReject", "postCancel");
        v.box(SF, 330, 270, "doFilterInternal");
        v.box(ST, 330, 440, "validate");
        v.box(M, c, 480, "getPending", "confirm", "reject", "cancel");
        v.box(UD, 420, 760, "lock");
        v.box(ID, c, 760, "list", "find", "findLocked", "overlap", "save");
        v.box(AC, 420, 1020, "accountId", "fullName", "status");
        v.box(AP, c, 1020, APPT_MEMBERS);
        v.box(EH, 2350, 270, "status");
        v.box(SR, 2350, 420, "record");
        v.box(IA, 2350, 590, "recordImmutableLog", "recordRejectedLog");
        v.box(IJ, 2350, 750, "schedule", "cancel");
        v.box(IN, 2350, 910, "send");
        v.dependency(F, C, "HTTPS / JSON", v.down(F, C, c));
        v.dependency(C, SF, "protected by",
            new Point(v.of(C).x, v.middle(SF)), new Point(v.right(SF), v.middle(SF)));
        v.association(SF, ST, "1", "1", true, null, v.down(SF, ST, 330));
        v.dependency(C, EH, "exception handled by",
            new Point(v.right(C), v.middle(EH)), new Point(v.of(EH).x, v.middle(EH)));
        v.association(EH, SR, "1", "1", true, null, v.down(EH, SR, 2350));
        v.association(C, M, "1", "1", true, null, v.down(C, M, c));
        v.dependency(SR, IA, null, v.down(SR, IA, 2350));
        v.association(M, UD, "1", "1", true, null,
            new Point(v.of(M).x, v.middle(M)), new Point(420, v.middle(M)), new Point(420, v.of(UD).y));
        v.association(M, ID, "1", "1", true, null, v.down(M, ID, c));
        services(v, 1900);
        v.association(UD, AC, "1", "0..*", true, null, v.down(UD, AC, 420));
        v.association(ID, AP, "1", "0..*", true, null, v.down(ID, AP, c));
        v.dependency(M, AP, null, new Point(v.right(M), v.bottom(M) - 8), new Point(1770, v.bottom(M) - 8),
            new Point(1770, v.middle(AP)), new Point(v.right(AP), v.middle(AP)));
        v.build();
    }
}
