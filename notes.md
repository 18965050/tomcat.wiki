# 踩过的坑及调优

## 踩过的坑

### 如何开启Tomcat自身日志记录
Tomcat拥有独立的日志记录系统.默认会依据jar包中的默认日志配置文件将日志记录在控制台输出上. 如果要自定义日志配置,需要:
1. 如果是非Embed API方式(即需要安装Tomcat), 则classpath中添加${CATALINA_HOME}/bin/tomcat-juli.jar包

2. 配置系统变量`java.util.logging.config.file`,`java.util.logging.manager`
    ```java
    System.setProperty("java.util.logging.config.file", "${logging.properties路径}");
    System.setProperty("java.util.logging.manager","org.apache.juli.ClassLoaderLogManager");
    ```
    
3. 参考默认的logging.properties配置进行修改,需要注意的是Host日志需要指定Engine和Host的name. 比如:
    ```xml
    org.apache.catalina.core.ContainerBase.[metis].[localhost].level = INFO
    org.apache.catalina.core.ContainerBase.[metis].[localhost].handlers = 2localhost.org.apache.juli.AsyncFileHandler
    ```
4. 在调优情况下建议开启如下配置
    ```xml
    # 会详细记录Tomcat组件加载过程和耗时
    org.apache.catalina.util.LifecycleBase.level = FINE
 
    # 记录Tld扫描的jar包,用于判断此jar包是否需要经过Tld扫描
    org.apache.jasper.compiler.TldLocationsCache.level = FINE
    ```

### 关于Context的reload
Tomcat Context有个配置属性reloadable, 在配置为true的情况下, 当/WEB-INF/classes或/WEB-INF/lib目录中的class或jar包发生变化就会实现Context自动加载.
要开启此项功能, 除了设置Context的reloadable属性为true,在Intellij中还需要注意配置应用的编译输出路径为/WEB-INF/classes, 如下图所示:
![intellij编译输出路径](attachment/img/reload-output-path.png)

实际测试中, 发现context reload的限制比较大. 比如我们的项目中用到了javassist字节码编译器, 在reload情况下就会报错(此问题未深究).另外,reload功能对资源使用影响也比较大,因此这个功能默认是关闭的

### Tomcat对WebSocket的支持
Tomcat 8.X版本支持Servlet3.1规范,即对websocket有完整的实现支持. 但在使用中发现Tomcat未提供对websocket message的编解码器实现.
因此将jetty对于websocket message的编解码器实现放入了我们基础开发框架chaos中, 方便tomcat websocket使用

### Embeded API支持XML解析
Tomcat Embeded API默认是不支持对XML配置文件的解析, 需要通过代码一行行的来进行配置. 
网上有人在Tomcat6中实现了扩展Embeded API对xml解析. 但在我们使用的8.5版本中并不成功. 
但根据这个思路以及对源码的分析, 我们最终也实现了此功能. 
```java
class ExtendedTomcat extends Tomcat {
    private Logger log = LoggerFactory.getLogger(this.getClass());
    private static final String RELATIVE_SERVERXML_PATH = "/conf/server.xml";
    
    /**
    * <pre>
    * 创建Digester对象, 用于XML解析. 
    * Catalina默认的createStartDigester方法不对外暴露  
    * </pre>
    */
    private static class ExtendedCatalina extends Catalina {
        @Override
        public Digester createStartDigester() {
            return super.createStartDigester();
        }
    }

    /**
    * <pre>
    * 此方法用于创建并返回Server及其内部组件对象.
    * 默认的实现为通过API的方式
    * </pre>
    */
    @Override
    public Server getServer() {
        if (server != null) {
            return server;
        }
        // 默认不开启JNDI. 开启时, 注意maven必须添加tomcat-dbcp依赖
        System.setProperty("catalina.useNaming", "false");
        ExtendedCatalina extendedCatalina = new ExtendedCatalina();

        //覆盖掉默认skip和scan的jar包配置
        System.setProperty(Constants.SKIP_JARS_PROPERTY,"");
        System.setProperty(Constants.SCAN_JARS_PROPERTY,"");

        Digester digester = extendedCatalina.createStartDigester();
        digester.push(extendedCatalina);
        try {
            server = ((ExtendedCatalina) digester
                .parse(new File(System.getProperty("catalina.base") + RELATIVE_SERVERXML_PATH))).getServer();
            // 设置catalina.base和catalna.home
            this.initBaseDir();
            return server;
        } catch (Exception e) {
            log.error("Error while parsing server.xml", e);
            throw new RuntimeException("server未创建,请检查server.xml(路径:" + System.getProperty("catalina.base")
                + RELATIVE_SERVERXML_PATH + ")配置是否正确");
        }
    }

}

//使用
ExtendedTomcat tomcat = new ExtendedTomcat();
tomcat.start();
tomcat.getServer().await();
```

### Context中path属性的设置
Context中的path如果要配置为根路径(ROOT path),请不要写成`path="/"`,否则启动会有警告.同时也不要不配置path,这样会报异常.应直接设置path属性为空字符串(`path=""`).
根据Tomcat配置文档说明, 只有server.xml配置文件中的Context才需要配置path属性, 其他情况下, path由context文件名或docBase决定

### globalResource和resource配置
Server元素中可以配置global resource,这是个通用配置,适用于所有元素的资源使用; 而Context元素中配置的resource只针对此Context有效.但由于我们部署时Server和Context一般是1:1对应的,因此放在哪里都可以

在Server元素中添加资源,可参考[Embeded API方式部署详细说明](embed-deploy.md "Embeded API方式部署详细说明")中的其他说明3

### default web.xml
web应用的部署描述符web.xml由Tomcat默认的web.xml和应用中WEB-INF/web.xml共同构成. 默认的web.xml有两个重要的Servlet:default和jsp.
如果web应用不使用jsp(比如ck-puck),可参考[Embeded API方式部署详细说明](embed-deploy.md "Embeded API方式部署详细说明")中的其他说明1.
 
另外, 如果需要查看两个web.xml合并后最终的配置是否正确, 可开启server.xml文件中Context元素属性logEffectiveWebXml(`logEffectiveWebXml="true"`), 用于打印最终的web.xml内容. 

### catalina.home和catalina.base的区别
系统变量`catalina.home`代表Tomcat的安装路径,而`catalina.base`则表示Tomcat的实例路径.由于Tomcat可启动多个实例,且每个实例的路径均不相同.
如果`catalina.base`变量为设置, 将采用`catalina.home`变量值, 即Tomcat实例配置为默认配置

- 如果采用Embeded API方式部署, 由于Embeded API未实际使用此变量,`catalina.home`可不设置,只需要设置`catalina.base`

- 如果采用非Embeded API方式部署(安装Tomcat), 则这两个系统变量均需要设置: 
  - 设置`catalina.home`避免将当前工作路径作为${catalina.home},从而导致加载不到${catalina.home}/lib目录下的公共jar包而输出日志警告
  
  - 设置`catalina.base`用于加载启动Tomcat实例的${catalina.base}/conf目录下的配置文件

## 调优

### 使用明确定义的连接线程池
Connector接收请求并转发给Engine处理是在线程池中获取的线程中进行的. 默认情况下,
如果我们不配置Executor线程池, 则Connector会创建一个内部的线程池并使用之. 这并非是个很好的方式:
- 内部线程池不便于管理和定位问题. 比如需要查看代码才知道线程名称等
- 配置并非一目了然, 对于Tomcat内部结构不了解的情况下不太清楚内部线程使用情况

因此,我们采用定义Executor元素, 使用明确定义的连接线程池

### Connector和Executor并发处理参数
Connector和Executor元素有如下属性是可以帮助我们调整并发和吞吐量的:

|元素          |属性           |默认值          |
| ------------ |:------------ |:------------ |
|Connector |maxConnections  |protocol采用HTTP1.1, NIO连接方式下为10000  |
|Connector |acceptCount  |100  |
|Connector |connectionTimeout  |60000ms  |
|Connector |processorCache  |200  |
|Executor |maxThreads  |200  |
|Executor |minSpareThreads  |25  |
|Executor |maxQueueSize  |Integer.MAX_VALUE  |

其原理为:
1. Connector在maxConnections未满的情况下可以接收外部请求处理
2. 如果Connector maxConnections已满的情况下,后续请求放入堆栈,直到堆栈大小超出acceptCount,则后续请求会被直接抛弃. 因此Connector接收请求的最大并发数为maxConnections+acceptCount
3. Connector将使用Executor中的线程进行Servlet处理.当线程池活跃线程数小于Executor的maxThreads时, 直接从线程池获取或创建线程执行
4. 当Executor的maxThreads满时, Connector将请求放入线程池的堆栈中, 直到堆栈大小超过maxQueueSize,则后续Connector已接收的请求将会直接抛弃.因此Executor接收请求的最大并发数为maxThreads+maxQueueSize
5. minSpareThreads为Executor中线程空闲时保持的最小活跃线程, 此值设置过大会导致大量线程存在, 资源浪费; 过小则可能存在周期性的大量并发访问需要频繁的创建线程, 影响性能
6. processorCache为协议处理器缓存Processor对象的大小. 一般配置为在非Servlet3.0异步请求的时候Executor maxThreads大小
7. 通过上述原理分析, 我们发现在默认配置中, 影响并发处理的瓶颈在于Executor的maxThreads,minSpareThreads和Connector的processorCache上, 因此对这些参数做了相应的优化


### SessionIdGenerator采用JVM熵池策略导致启动缓慢
这是网上报出的一个问题. 详细的说明和原理可参考[JVM上的随机数与熵池策略 ](https://yq.aliyun.com/articles/20356 "JVM上的随机数与熵池策略").
此问题在我们搭建的环境中并未出现, 但为以防万一, 建议还是添加启动参数`-Djava.security.egd=file:/dev/./urandom`

### 过多Jar包扫描导致启动缓慢
Tomcat实例在启动时会根据扫描配置和依赖的jar包确定需要扫描哪些jar包,用于分析jar包中是否含有webxml fragment(web模块),tld, websocket等配置.
Tomcat默认扫描配置skip掉的jar包很少, 导致默认情况下依赖的jar包基本会被扫描并分析.
在测试环境中发现使用默认配置, metis-app-mount应用有117个jar包需要被扫描, 耗时约为20秒.

通过代码分析和配置文档阅读, 我们发现JarScanFilter元素如下配置项可用于自定义需要扫描的jar包

|属性          |说明           |
| ------------ |:------------ |
|pluggabilitySkip |定义分析Servlet3.0 pluggable特性需要跳过的jar包  |
|pluggabilityScan |定义分析Servlet3.0 pluggable特性需要扫描的jar包  |
|defaultPluggabilityScan |设置为true, 则一个jar包如果不满足pluggabilitySkip设置的模式或满足pluggabilityScan设置的模式就会被扫描;<br /> 设置为false, 则一个jar包如果满足pluggabilityScan设置的模式且不满足pluggabilitySkip设置的模式就会被扫描; |
|tldSkip |定义分析tld需要跳过的jar包  |
|tldScan |定义分析tld需要扫描的jar包  |
|defaultTldScan |设置为true, 则一个jar包如果不满足tldSkip设置的模式或满足tldScan设置的模式就会被扫描;<br /> 设置为false, 则一个jar包如果满足tldScan设置的模式且不满足tldSkip设置的模式就会被扫描;  |

通常, 我们只需要扫描含有tld文件jar包,其他的包均不需要扫描. 因此:
- 首先,屏蔽掉默认规则, 在启动类的`ExtendedTomcat.getServer()`方法中设置默认skip和scan参数均为空:
```java
System.setProperty(Constants.SKIP_JARS_PROPERTY,"");
System.setProperty(Constants.SCAN_JARS_PROPERTY,"");
```

- 对于使用JSP的web应用建议如下配置:
```xml
<JarScanFilter pluggabilitySkip="*.jar" pluggabilityScan=""
                           defaultPluggabilityScan="true" tldSkip="*.jar"
                           tldScan="spring-webmvc*.jar,shiro-web*.jar,jstl*.jar" defaultTldScan="true"/>
```

- 对于不使用JSP的web应用建议如下配置:
```xml
<JarScanFilter pluggabilitySkip="*.jar" pluggabilityScan=""
                           defaultPluggabilityScan="true" tldSkip="*.jar"
                           tldScan="" defaultTldScan="true"/>
```

TBD...



