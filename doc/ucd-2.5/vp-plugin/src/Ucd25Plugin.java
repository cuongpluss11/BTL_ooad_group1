import java.awt.Point;
import java.io.File;
import java.util.*;

import com.vp.plugin.*;
import com.vp.plugin.diagram.*;
import com.vp.plugin.diagram.connector.IMessageUIModel;
import com.vp.plugin.diagram.shape.IClassUIModel;
import com.vp.plugin.model.*;
import com.vp.plugin.model.factory.IModelElementFactory;

/** Dựng sơ đồ UC 2.5 (Nộp báo cáo) trong Visual Paradigm. Tham số: thư mục xuất kết quả. */
public class Ucd25Plugin implements VPPlugin, VPPluginCommandLineSupport {
    private final IModelElementFactory factory = IModelElementFactory.instance();
    private DiagramManager diagrams;
    private final Map<String, IClass> classes = new LinkedHashMap<>();
    private final Map<String, IPackage> packages = new HashMap<>();

    public void loaded(VPPluginInfo info) {}
    public void unloaded() {}

    public void invoke(String[] args) {
        try {
            File out = new File(args[0]);
            ProjectManager projects = ApplicationManager.instance().getProjectManager();
            System.out.println("newProject=" + projects.newProject());
            diagrams = ApplicationManager.instance().getDiagramManager();
            defineClasses();
            export(sequence1a(), new File(out, "png/Hinh_2_5_1a.png"));
            export(vopc1b(), new File(out, "png/Hinh_2_5_1b.png"));
            System.out.println("save=" + projects.saveProjectAs(new File(out, "UC2.5-Nop-bao-cao.vpp")));
        } catch (Throwable error) {
            error.printStackTrace(System.out);
        }
    }

    private void export(IDiagramUIModel diagram, File file) throws Exception {
        file.getParentFile().mkdirs();
        ExportDiagramAsImageOption option = new ExportDiagramAsImageOption(ExportDiagramAsImageOption.IMAGE_TYPE_PNG);
        option.setScale(2f); // ảnh nét khi chèn vào tài liệu
        ApplicationManager.instance().getModelConvertionManager().exportDiagramAsImage(
            diagram, file, option);
        System.out.println("exported " + file + " " + file.length());
    }

    // ---------------- mô hình lớp dùng chung cho mọi sơ đồ ----------------
    private IClass type(String packageName, String name, boolean isInterface) {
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
        return created;
    }

    private void attribute(String owner, String name, String typeName) {
        IAttribute attribute = classes.get(owner).createAttribute();
        attribute.setName(name);
        attribute.setType(typeName);
        attribute.setVisibility("private");
    }

    /** params: "ten:Kieu, ten:Kieu" */
    private IOperation operation(String owner, String name, String params, String returns) {
        IOperation operation = classes.get(owner).createOperation();
        operation.setName(name);
        operation.setVisibility("public");
        operation.setReturnType(returns);
        for (String pair : params.split(",")) {
            String[] parts = pair.trim().split(":");
            IParameter parameter = operation.createParameter();
            parameter.setName(parts[0]);
            parameter.setType(parts[1]);
        }
        return operation;
    }

    private void defineClasses() {
        String domain = "Business Services::Domain::ResearchTopic";
        String external = "Business Services::ExternalSystemInterfaces";
        type("Presentation", "ReportSubmissionForm", false);
        operation("ReportSubmissionForm", "submitReport", "topicId:String, summary:String, file:FileData", "void");
        IOperation shown = classes.get("ReportSubmissionForm").createOperation();
        shown.setName("displaySubmissionSuccess");
        shown.setVisibility("public");
        shown.setReturnType("void");
        type("Application::Student & Lecturer Activities", "ReportTrackingManager", false);
        operation("ReportTrackingManager", "submitProgressReport",
            "studentId:String, topicId:String, dto:ReportSubmitDTO, file:FileData", "ProgressReport");
        type(domain, "ProgressReport", false);
        attribute("ProgressReport", "reportId", "String");
        attribute("ProgressReport", "reportType", "ReportTypeEnum");
        attribute("ProgressReport", "phaseNumber", "int");
        attribute("ProgressReport", "versionNo", "int");
        attribute("ProgressReport", "submissionStatus", "ReportStatusEnum");
        attribute("ProgressReport", "submittedAt", "DateTime");
        attribute("ProgressReport", "attachmentFileId", "String");
        operation("ProgressReport", "createWithDeadlineTag",
            "dto:ReportSubmitDTO, file:AttachmentMetadata, serverNow:DateTime", "ProgressReport");
        type(external, "IFileSecurityAndStorageSystem", true);
        operation("IFileSecurityAndStorageSystem", "uploadSecureAttachment",
            "file:FileData, type:AttachmentType", "AttachmentMetadata");
        type(external, "INotificationSystem", true);
        operation("INotificationSystem", "sendUserNotification", "recipient:Account, notification:Notification", "void");
        type(external, "IAuditLogSystem", true);
        operation("IAuditLogSystem", "recordImmutableLog", "event:AuditEvent", "AuditLog");
    }

    // ---------------- biểu đồ tuần tự ----------------
    private static final class Line {
        IInteractionLifeLine lifeLine;
        IModelElement actor;
        IDiagramElement shape;
        int x;
        final List<int[]> spans = new ArrayList<>();
        final List<IActivation> activations = new ArrayList<>();
        final List<IDiagramElement> bars = new ArrayList<>();
        IModelElement model() { return actor != null ? actor : lifeLine; }
        int at(int y) {
            for (int i = 0; i < spans.size(); i++) if (y >= spans.get(i)[0] && y <= spans.get(i)[1]) return i;
            return -1;
        }
    }

    private Line actor(IDiagramUIModel diagram, String name, int x, int height) {
        Line line = new Line();
        IInteractionActor actor = factory.createInteractionActor();
        actor.setName(name);
        line.actor = actor;
        line.x = x;
        line.shape = diagrams.createDiagramElement(diagram, actor);
        line.shape.setBounds(x - 25, 40, 50, height);
        return line;
    }

    private Line object(IDiagramUIModel diagram, String className, int x, int width, int height) {
        Line line = new Line();
        line.lifeLine = factory.createInteractionLifeLine();
        line.lifeLine.setName("");
        line.lifeLine.setBaseClassifier(classes.get(className));
        line.x = x;
        line.shape = diagrams.createDiagramElement(diagram, line.lifeLine);
        line.shape.setBounds(x - width / 2, 40, width, height);
        return line;
    }

    private void bar(IDiagramUIModel diagram, Line line, int from, int to) {
        IActivation activation = factory.createActivation();
        line.lifeLine.addActivation(activation);
        IDiagramElement shape = diagrams.createDiagramElement(diagram, activation);
        shape.setBounds(line.x - 5, from, 10, to - from);
        line.spans.add(new int[] {from, to});
        line.activations.add(activation);
        line.bars.add(shape);
    }

    private void message(IDiagramUIModel diagram, int number, Line from, Line to, String text, int y, boolean isReturn) {
        IMessage message = factory.createMessage();
        message.setName(text);
        message.setSequenceNumber(String.valueOf(number));
        message.setActionType(isReturn ? factory.createActionTypeReturn() : factory.createActionTypeCall());
        message.setFrom(from.model());
        message.setTo(to.model());
        int source = from.at(y), target = to.at(y);
        if (source >= 0) message.setFromActivation(from.activations.get(source));
        if (target >= 0) message.setToActivation(to.activations.get(target));
        int direction = to.x > from.x ? 1 : -1;
        int startX = from.x + (source >= 0 ? 5 * direction : 0);
        int endX = to.x - (target >= 0 ? 5 * direction : 0);
        IDiagramElement connector = diagrams.createConnector(diagram, message,
            source >= 0 ? from.bars.get(source) : from.shape,
            target >= 0 ? to.bars.get(target) : to.shape,
            new Point[] {new Point(startX, y), new Point(endX, y)});
        connector.resetCaption();
    }

    private IDiagramUIModel sequence1a() {
        IInteractionDiagramUIModel diagram = (IInteractionDiagramUIModel)
            diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_INTERACTION_DIAGRAM);
        diagram.setName("Hinh 2.5.1a - Sequence UC 2.5 (Giao dien he thong con)");
        diagram.setShowSequenceNumbers(true);
        diagram.setShowActivations(true);

        int first = 130, step = 48, height = first + step * 12 - 40;
        int[] y = new int[13];
        for (int i = 1; i <= 12; i++) y[i] = first + (i - 1) * step;

        Line student = actor(diagram, "Student", 60, height);
        Line form = object(diagram, "ReportSubmissionForm", 275, 160, height);
        Line manager = object(diagram, "ReportTrackingManager", 560, 170, height);
        Line files = object(diagram, "IFileSecurityAndStorageSystem", 855, 200, height);
        Line report = object(diagram, "ProgressReport", 1025, 110, height);
        Line notify = object(diagram, "INotificationSystem", 1180, 140, height);
        Line audit = object(diagram, "IAuditLogSystem", 1345, 130, height);

        bar(diagram, form, y[1], y[12]);
        bar(diagram, manager, y[2], y[11]);
        bar(diagram, files, y[3], y[4]);
        bar(diagram, report, y[5], y[6]);
        bar(diagram, notify, y[7], y[8]);
        bar(diagram, audit, y[9], y[10]);

        message(diagram, 1, student, form, "submitReport(topicId, summary, file)", y[1], false);
        message(diagram, 2, form, manager, "submitProgressReport(studentId, topicId, dto, file)", y[2], false);
        message(diagram, 3, manager, files, "uploadSecureAttachment(file, PROGRESS_REPORT)", y[3], false);
        message(diagram, 4, files, manager, "attachmentMetadata", y[4], true);
        message(diagram, 5, manager, report, "createWithDeadlineTag(dto, attachmentMetadata, serverNow)", y[5], false);
        message(diagram, 6, report, manager, "progressReport", y[6], true);
        message(diagram, 7, manager, notify, "sendUserNotification(supervisorAccount, newReportNotif)", y[7], false);
        message(diagram, 8, notify, manager, "void", y[8], true);
        message(diagram, 9, manager, audit, "recordImmutableLog(submitReportEvent)", y[9], false);
        message(diagram, 10, audit, manager, "auditLog", y[10], true);
        message(diagram, 11, manager, form, "progressReport", y[11], true);
        message(diagram, 12, form, student, "displaySubmissionSuccess()", y[12], true);
        return diagram;
    }

    // ---------------- biểu đồ lớp VOPC ----------------
    private IDiagramElement box(IClassDiagramUIModel diagram, String name, int x, int y, int width, int height) {
        IClassUIModel shape = (IClassUIModel) diagrams.createDiagramElement(diagram, classes.get(name));
        shape.setShowEmptyCompartments(IClassDiagramUIModel.SHOW_CLASS_EMPTY_COMPARTMENTS_YES);
        shape.setShowOperationSignature(true);
        shape.setShowParameterNameInOperationSignature(true);
        shape.setShowOperationParameterDirection(false);
        shape.setShowClassMemberMultiplicity(false);
        shape.setShowReceptionType(0); // 0 = Hide all
        shape.setBounds(x, y, width, height);
        shape.resetCaption();
        return shape;
    }

    private void association(IClassDiagramUIModel diagram, String from, String to, IDiagramElement a, IDiagramElement b,
                             String fromMultiplicity, String toMultiplicity, Point... points) {
        IAssociation association = factory.createAssociation();
        association.setFrom(classes.get(from));
        association.setTo(classes.get(to));
        IAssociationEnd source = (IAssociationEnd) association.getFromEnd();
        IAssociationEnd target = (IAssociationEnd) association.getToEnd();
        source.setMultiplicity(fromMultiplicity);
        target.setMultiplicity(toMultiplicity);
        source.setNavigable(IAssociationEnd.NAVIGABLE_NAV_UNSPECIFIED);
        target.setNavigable(IAssociationEnd.NAVIGABLE_NAV_NAVIGABLE);
        diagrams.createConnector(diagram, association, a, b, points).resetCaption();
    }

    private void dependency(IClassDiagramUIModel diagram, String from, String to, IDiagramElement a, IDiagramElement b,
                            Point... points) {
        IDependency dependency = factory.createDependency();
        dependency.setFrom(classes.get(from));
        dependency.setTo(classes.get(to));
        diagrams.createConnector(diagram, dependency, a, b, points).resetCaption();
    }

    private IDiagramUIModel vopc1b() {
        IClassDiagramUIModel diagram = (IClassDiagramUIModel)
            diagrams.createDiagram(IDiagramTypeConstants.DIAGRAM_TYPE_CLASS_DIAGRAM);
        diagram.setName("Hinh 2.5.1b - VOPC UC 2.5 (Giao dien he thong con)");
        diagram.setShowClassEmptyCompartments(IClassDiagramUIModel.SHOW_CLASS_EMPTY_COMPARTMENTS_YES);

        int centre = 740;
        IDiagramElement form = box(diagram, "ReportSubmissionForm", centre - 245, 30, 490, 90);
        IDiagramElement manager = box(diagram, "ReportTrackingManager", centre - 340, 190, 680, 70);
        IDiagramElement report = box(diagram, "ProgressReport", 40, 340, 660, 180);
        IDiagramElement files = box(diagram, "IFileSecurityAndStorageSystem", 780, 390, 540, 80);
        IDiagramElement notify = box(diagram, "INotificationSystem", 140, 680, 520, 80);
        IDiagramElement audit = box(diagram, "IAuditLogSystem", 820, 590, 420, 80);

        association(diagram, "ReportSubmissionForm", "ReportTrackingManager", form, manager, "1", "1",
            new Point(centre, 120), new Point(centre, 190));
        association(diagram, "ReportTrackingManager", "ProgressReport", manager, report, "1", "0..*",
            new Point(540, 260), new Point(540, 340));
        dependency(diagram, "ReportTrackingManager", "IFileSecurityAndStorageSystem", manager, files,
            new Point(950, 260), new Point(950, 390));
        dependency(diagram, "ReportTrackingManager", "INotificationSystem", manager, notify,
            new Point(centre - 15, 260), new Point(centre - 15, 720), new Point(660, 720));
        dependency(diagram, "ReportTrackingManager", "IAuditLogSystem", manager, audit,
            new Point(centre + 15, 260), new Point(centre + 15, 630), new Point(820, 630));
        return diagram;
    }
}
