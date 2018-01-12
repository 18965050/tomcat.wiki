# Embeded API方式部署详细说明

## 通用
1. MAVEN配置文件中添加Tomcat依赖:

    ```xml
    <dependency>
      <groupId>org.apache.tomcat.embed</groupId>
      <artifactId>tomcat-embed-core</artifactId>
      <version>8.5.24</version>
    </dependency>
    
    <dependency>
      <groupId>org.apache.tomcat.embed</groupId>
      <artifactId>tomcat-embed-jasper</artifactId>
      <version>8.5.24</version>
    </dependency> 
    ```
    并去除原先对resin,jetty等jar包依赖. 确认最终依赖的servlet-api版本>=3.1.0, JDK>=7

2. 在web应用路径`${webroot}/src/main/resource`目录下创建`tomcat/conf`目录, 并拷贝[server.xml](http://git.xyz.cn/dream/metis/blob/feature/1.1.19/metis-app/metis-app-mount/src/main/resources/tomcat/conf/server.xml "server.xml")和[web.xml](http://git.xyz.cn/dream/metis/blob/feature/1.1.19/metis-app/metis-app-mount/src/main/resources/tomcat/conf/web.xml "web.xml")到此路径下,
   此两个配置文件一般不需要修改. 

3. 在web应用路径`${webroot}/src/main/java`目录下创建java package`cn.xyz.server.bootstrap`, 并在此包中创建启动类.
   可拷贝[EmbedTomcatMountWebServer](http://git.xyz.cn/dream/metis/blob/feature/1.1.19/metis-app/metis-app-mount/src/main/java/cn/xyz/server/bootstrap/EmbedTomcatMountWebServer.java "EmbedTomcatMountWebServer")并做如下修改:
   
   a. 修改文件名,目前启动类的命名规则为 `EmbedTomcat+应用名+Server`
   
   b. 修改Tomcat Connector端口号(CONNECTOR_PORT), 目前端口号的使用规范为从9000开始的未被占用的端口号, 每个项目最多占用10个端口号.
      现已被占用的端口号使用如下:
      ![已分配的端口占用](images/app-connector-ports.png)

4. `.gitignore`文件中添加对tomcat日志路径和脚本路径(jsp编译)的忽略

    ```git
    # tomcat
    **/tomcat/work/
    **/tomcat/logs/
    ```
 
5. web应用直接启动类启动即可

## 其他说明
1. 如果web应用不依赖JSP,请做如下修改:
  
  a. pom.xml去除对tomcat-embed-jasper的依赖
  
  b. default web.xml(`${webroot}/src/main/resource/tomcat/conf/web.xml`)去除JspServlet. 即**注释**掉如下配置:
  
  ```xml
  <servlet>
    <servlet-name>jsp</servlet-name>
    <servlet-class>org.apache.jasper.servlet.JspServlet</servlet-class>
    <init-param>
      <param-name>fork</param-name>
      <param-value>false</param-value>
    </init-param>
    <init-param>
      <param-name>xpoweredBy</param-name>
      <param-value>false</param-value>
    </init-param>
    <init-param>
      <param-name>keepgenerated</param-name>
      <param-value>false</param-value>
    </init-param>
    <load-on-startup>3</load-on-startup>
  </servlet>
  
  <servlet-mapping>
    <servlet-name>jsp</servlet-name>
    <url-pattern>*.jsp</url-pattern>
    <url-pattern>*.jspx</url-pattern>
  </servlet-mapping>  
  ```
  
  c. server.xml(`${webroot}/src/main/resource/tomcat/conf/server.xml`)配置文件中`JarScanFilter`标签的属性`pluggabilityScan`设置为空字符串(""),即
  
  ```xml
  <JarScanFilter pluggabilitySkip="*.jar" pluggabilityScan=""/>
  ```
  
2. 如果需要自定义Connector 连接端口而不使用默认值, 可通过设置系统参数`-Dtomcat.connector.port`来覆盖.
   同理,需要修改自定义Server的关闭端口,可通过设置系统参数`-Dtomcat.server.shutdownPort`来覆盖(默认为系统参数`tomcat.connector.port`的值+10000)
  
3. 我们已经放弃了Tomcat配置文件中JNDI的配置(目前JNDI用于数据源配置). 如果你想使用的话, 请做如下修改:
    
    a. server.xml中添加Listener和Resource节点. 例如:
    
    ```xml
    <Server port="8005" shutdown="SHUTDOWN">
      ......
      <Listener className="org.apache.catalina.mbeans.GlobalResourcesLifecycleListener"/>
   
      <GlobalNamingResources>
    
        <Resource
          name="jdbc/InsDatabase"
          type="javax.sql.DataSource"
          url="jdbc:oracle:thin:@192.168.51.92:1521:ins"
          driverClassName="oracle.jdbc.driver.OracleDriver"
          username="ins"
          password="instest"
          maxTotal="200"
          maxIdle="10"
        />
    
      </GlobalNamingResources> 
      ...... 
   </Server>  
    ```
    
    b. web.xml(可以是默认的,也可以是应用的)添加资源引用配置,例如:
    
    ```xml
    <resource-ref>
      <description>Oracle Datasource</description>
      <res-ref-name>jdbc/InsDatabase</res-ref-name>
      <res-type>javax.sql.DataSource</res-type>
    </resource-ref>    
    ```
    
    c. 启动类中将如下代码
    
    ```java
    System.setProperty("catalina.useNaming", "false");
    ```
    
    修改为:
    
    ```java
    System.setProperty("catalina.useNaming", "true");
    ```
    
    d. maven配置文件pom.xml中添加对tomcat-dbcp依赖:
    
    ```xml
    <dependency>
      <groupId>org.apache.tomcat</groupId>
      <artifactId>tomcat-dbcp</artifactId>
      <version>8.5.24</version>
    </dependency>
    ```
