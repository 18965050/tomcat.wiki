# 组成元素

- **Server**: 代表了整个Catalina Servlet容器. 可以理解为一个虚拟机
- **Service**: 由一个Engine和一个或多个Connector组成, 可以理解为Connector和Engine的包装器.
- **Executor**: 用于Connector请求共享的线程池. 放在Service元素内, 且必须在Connector元素前.
- **Connector**: 负责接收浏览器的发过来的tcp连接请求，创建一个 Request 和 Response 对象分别用于和请求端交换数据，然后会产生一个线程来处理这个请求并把产生的 Request 和 Response 对象传给处理这个请求的线程
- **Engine**: 表示一个完整的Servlet引擎. 用于从Connector接收和处理所有的Request,并将Response返回为Connector. Engine可包含一个或多个Host
- **Host**: 虚拟主机. 可包含一个或多个Context
- **Context**: 一个Context对应一个Web应用

除此之外, Tomcat其他主要节点包括:
- **Listener**: 用于配置`org.apache.catalina.LifecycleListener`实现类.可放在Server,Engine,Host和Context元素内.由于这些元素均实现了`org.apache.catalina.Lifecycle`接口, 因此可以监听`org.apache.catalina.LifecycleEvent`事件并做相应的处理
- **GlobalNamingResources**: 用于定义Server使用的全局JNDI资源. 放在Server元素内,注意此节点配合`org.apache.catalina.mbeans.GlobalResourcesLifecycleListener`使用
- **Resource**: 用于定义Web应用使用的JNDI资源. 放在Context元素内
- **Valve**: Tomcat请求响应处理流程Pipeline中的一个阀门. 类似于Servlet中的Filter,用于请求和响应的拦截处理. 可放在Engine,Host和Context元素内
- **Manager**: 放在Context元素内, 用于Http Session管理
- **Loader**: 放在Context元素内, 表示Web应用的类加载器.自定义的ClassLoader必须遵循Servlet规范.如不指定,使用默认的`org.apache.catalina.loader.WebappClassLoader`
- **Realm**: 用于Servlet规范中的容器安全管理(Container Managed Security),可放在Engine,Host和Context元素内

![Tomcat元素](attachment/img/tomcat-component.png)

