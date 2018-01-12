# Intellij中环境搭建
目前在Intellij编辑环境中总结出4种搭建方式.

## 方式一(Deploy 方式)
Intellij中默认安装了Tomcat插件,可非常方便的deploy web app应用并启动. 配置步骤如下:
1. 下载并解压[Tomcat 8.5.24](http://apache.01link.hk/tomcat/tomcat-8/v8.5.24/bin/apache-tomcat-8.5.24.tar.gz "Tomcat 8.5.24"),设置环境变量`CATALINA_HOME`为安装路径

2. Intellij中 Run/Debug Configurations ==>New Tomcat Server ==>local
![Deploy方式步骤1](attachment/img/deploy-mode-1.png)

3. 在右边出现的界面Server Tab页中配置HTTP Port等:
![Deploy方式步骤2](attachment/img/deploy-mode-2.png)
如果希望应用启动自动浏览器加载页面, 可设置其中的"Open Browser"相关选项

4. 在deployment Tab页面中选择要deploy的web应用:
![Deploy方式步骤3](attachment/img/deploy-mode-3.png)

其原理为使用上图的配置项替换`${CATALINA_HOME}/conf`目录中默认配置文件对应的配置项,并将web app应用deploy到${user.home}/system/tomcat目录下并启动.

这种配置方式虽然简单, 但不推荐.原因如下:
1. web项目应该有自己的启动配置文件, 而不应该采用默认的配置文件替换

2. 这种方式下,会先进行build,再将build输出copy并deploy到某个目录下,多出了一份build输出文件, 没有必要

## 方式二(Maven 方式)
Tomcat提供有maven plugin,支持maven 启动. 步骤如下:
1. 同方式一步骤1

2. maven 添加plugin依赖, 例如:
```xml
<plugin>
  <groupId>org.apache.tomcat.maven</groupId>
  <artifactId>tomcat7-maven-plugin</artifactId>
  <configuration>
    <port>84</port>
    <path>/</path>
    <systemProperties>
      <spring.profiles.active>develop</spring.profiles.active>
      <dubbo.resolve.file>${project.basedir}/src/main/resources/properties/dubbo-resolve.properties</dubbo.resolve.file>
    </systemProperties>
  </configuration>
</plugin>
```

3. 运行`mvn tomcat:run`, 会自动执行项目编译,打包和运行

这种配置方式依旧不推荐, 原因如下:
1. maven-tomcat-plugin 更新缓慢,最新的发布版本还是2013年的

2. 功能支持比较简单, 且线上我们不会通过这种方式启动

##方式三(标准方式)
这种方式和执行`${CATALINA_HOME}/bin/catalina.sh`脚本启动原理相同. 通过分析Tomcat启动脚本和源码, 发现其启动入口类为`org.apache.catalina.startup.Bootstrap`,因此我们可以直接采用java Bootstrap命令启动.步骤如下:
1. 同方式一步骤1

2. 应用`根路径(${webroot})/src/main/resources`目录下创建`tomcat/conf`目录, 添加并整理tomcat启动配置文件, 可参考[标准方式tomcat启动配置文件](http://git.xyz.cn/dream/metis/tree/feature/1.1.19/support/tomcat/conf "标准方式tomcat启动配置文件")

3. 编写启动类并启动. 可参考[TomcatMountWebServer](http://git.xyz.cn/dream/metis/blob/feature/1.1.19/support/tomcat/java/TomcatMountWebServer.java "TomcatMountWebServer")

这种方式实现了一个Tomcat版本安装可启动多个不同应用实例的要求, 是一种比较好的方式. 但最终我们还是放弃了这种方式,原因在于:
1. 需要手动下载并安装Tomcat

2. 编写启动类和启动时MAVEN配置文件需要依赖Tomcat的相关jar包, 但这些包在Tomcat安装路径下均存在,这样造成了jar重复的问题 


## 方式四(Embeded 方式)
Tomcat提供了Embeded API, 可通过代码方式启动. 步骤如下:
1. Maven添加jar包依赖:
```xml
  <dependency>
    <groupId>org.apache.tomcat.embed</groupId>
    <artifactId>tomcat-embed-core</artifactId>
    <version>8.5.24</version>
  </dependency>
  
  <!-- JSP编译依赖,不使用JSP以下依赖可去除, 同时注销掉default web.xml中的JspServlet -->
  <dependency>
    <groupId>org.apache.tomcat.embed</groupId>
    <artifactId>tomcat-embed-jasper</artifactId>
    <version>8.5.24</version>
  </dependency>  
```
2. 应用`根路径(${webroot})/src/main/resources`目录下创建`tomcat/conf`目录, 添加并整理tomcat启动配置文件, 可参考[Embed方式tomcat启动配置文件](http://git.xyz.cn/dream/metis/tree/feature/1.1.19/metis-app/metis-app-mount/src/main/resources/tomcat/conf "Embed方式tomcat启动配置文件")

3. 编写启动类启动. 具体可参考metis-app-mount应用中的[EmbedTomcatMountWebServer](http://git.xyz.cn/dream/metis/blob/feature/1.1.19/metis-app/metis-app-mount/src/main/java/cn/xyz/server/bootstrap/EmbedTomcatMountWebServer.java "EmbedTomcatMountWebServer")

这是我们最终推荐的环境搭建方式,原因如下:
1. Tomcat Embeded API默认不支持Tomcat XML配置文件的读取,我们对其进行了改造,使之支持; 方便了Tomcat参数配置和调整

2. 这种方式不需要安装Tomcat,避免了方式三的缺陷

3. 各种环境(开发, 测试, 正式)相同部署和启动方式, 形式统一, 便于维护 




