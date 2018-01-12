# 配置
Tomcat所有的元素配置均可在[Tomcat8.5 config](http://tomcat.apache.org/tomcat-8.5-doc/config/index.html "Tomcat8.5 config")中找到, 这里不再赘述. 

下面说明下整理出的各元素的主要配置:
## **Server**

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|port |Tomcat关闭命令的TCP Port,如果在Daemon模式(比如windows Service模式下),可禁用(设置为-1)|配置情况下, 要求不同Server port不同 |

## **Executor**

Executor用于Connector请求处理的共享线程池.如果不配置, 则Connector对每个请求将会创建并使用内部线程池.

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|name |线程池名称  |要求唯一, 供Connector元素的executor属性使用 |
|namePrefix |线程名称前缀  | |
|maxThreads |最大活跃线程数  |默认200 |
|minSpareThreads |最小活跃线程数  |默认25 |
|maxIdleTime |当前活跃线程大于minSpareThreads时,idle线程关闭的等待最大时间  |默认60000ms |
|maxQueueSize |线程池满情况下的请求排队大小  |默认Integer.MAX_VALUE |

## **Connector**

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|asyncTimeout |Servlet3.0规范中的异步请求超时  |默认30s |
|port |请求连接的TCP Port  |设置为0,则会随机选取一个未占用的端口号 |
|protocol |协议. 一般情况下设置为 HTTP/1.1,这种情况下连接模型会在NIO和APR/native中自动根据配置选择  | |
|URIEncoding |对URI的编码方式.  |如果设置系统变量org.apache.catalina.STRICT_SERVLET_COMPLIANCE为true,使用 ISO-8859-1编码;如果未设置此系统变量且未设置此属性, 使用UTF-8编码 |
|useBodyEncodingForURI |是否采用指定的contentType而不是URIEncoding来编码URI中的请求参数  | |

以下属性在标准的Connector(NIO, NIO2 和 APR/native)中有效:

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|acceptCount |当最大请求连接maxConnections满时的最大排队大小 |默认100,注意此属性和Executor中属性maxQueueSize的区别.这个指的是请求连接满时的堆栈大小,Executor的maxQueueSize指的是处理线程满时的堆栈大小 |
|connectionTimeout |请求连接超时 |默认60000ms |
|executor |指定配置的线程池名称 | |
|keepAliveTimeout |keeAlive超时时间 |默认值为connectionTimeout配置值.-1表示不超时  |
|maxConnections |最大连接数 |连接满时后续连接放入最大为acceptCount的队列中. 对 NIO和NIO2连接,默认值为10000;对 APR/native,默认值为8192  |
|maxThreads |如果指定了Executor, 此属性忽略;否则为Connector创建的内部线程池最大值 |默认200  |
|minSpareThreads |如果指定了Executor, 此属性忽略;否则为Connector创建线程池的最小活跃线程数 |默认10  |
|processorCache |协议处理器缓存Processor对象的大小 |-1表示不限制.当不使用servlet3.0的异步处理情况下: 如果配置Executor,配置为Executor的maxThreads;否则配置为Connnector的maxThreads. 如果使用Serlvet3.0异步处理, 取maxThreads和maxConnections的最大值 |

## **Engine**

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|name |名称 |用于日志输出 |

## **Host**

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|name |名称 |用于日志输出 |
|appBase |虚拟主机对应的应用基础路径 |可以是个绝对路径, 或${CATALINA_BASE}相对路径 |
|xmlBase |虚拟主机XML基础路径,里面应该有Context xml配置文件 |可以是个绝对路径, 或${CATALINA_BASE}相对路径 |
|createDirs |当appBase和xmlBase不存在时,是否创建目录 |默认为true |
|autoDeploy |是否周期性的检查appBase和xmlBase并deploy web应用和context描述符 |默认为true |
|deployIgnore |忽略deploy的正则 | |
|deployOnStartup |Tomcat启动时是否自动deploy |默认为true |
|failCtxIfServletStartFails |配置为true情况下,任何load-on-startup >=0的servlet启动失败,则其对应的Contxt也启动失败 |默认为false |

默认实现`StandardHost`还支持如下属性配置:

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|copyXML |应用中的/META-INF/context.xml在deploy时会拷贝到xmlBase路径下 | |
|unpackWARs |是否解压war包 | 默认为true|
|workDir |内部Context通用的workDir |可用于jsp编译输出路径 |

## **Context**

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|altDDName |web.xml部署描述符路径 |默认 /WEB-INF/web.xml |
|docBase |Context的Root路径|和Host的appBase相结合, 可确定web应用的实际目录 |
|failCtxIfServletStartFails |同Host中的failCtxIfServletStartFails, 只对当前Context有效 |默认为false |
|logEffectiveWebXml |是否日志打印web.xml内容(web.xml由默认的web.xml和应用中的web.xml组成) |默认为false |
|path |web应用的context path |如果为根路径,则配置为空字符串(""), 不能不配置 |
|privileged |是否使用Tomcat提供的manager servlet | |
|reloadable | /WEB-INF/classes/ 和/WEB-INF/lib/ 目录中class文件发生变化是否自动重新加载 |默认为false |
|swallowOutput |true情况下, System.out和System.err输出将被定向到web应用日志中  |默认为false |

默认实现`StandardContext`还支持如下属性配置:

|属性           |说明           |备注           |
| ------------ |:------------ |:------------ |
|copyXML |应用中的/META-INF/context.xml在deploy时会拷贝到xmlBase路径下 | |
|unpackWARs |是否解压war包 | 默认为true|
|useNaming |true情况下运行JNDI InitialContext | 默认为true|
|workDir |Context临时的脚本工作路径 |可用于jsp编译输出路径 |









