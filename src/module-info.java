module MySQL_DBViewer_V2 {
	requires java.desktop;
	requires java.sql;
	requires com.google.gson;
	requires org.junit.jupiter.api;
	opens logik_Controller to org.junit.platform.commons;
}
