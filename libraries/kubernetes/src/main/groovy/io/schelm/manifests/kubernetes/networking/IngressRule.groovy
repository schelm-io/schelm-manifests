// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressRule {
    /** host is the fully qualified domain name of a network host, as defined by RFC 3986. Note the following deviations from the "host" part of the URI as defined in RFC 3986: 1. IPs are not allowed. Currently an IngressRuleValue can only apply to    the IP in the Spec of the parent Ingress. 2. The `:` delimiter is not respected because ports are not allowed. 	  Currently the port of an Ingress is implicitly :80 for http and 	  :443 for https. Both these may change in the future. Incoming requests are matched against the host before the IngressRuleValue. If the host is unspecified, the Ingress routes all traffic based on the specified IngressRuleValue.  host can be "precise" which is a domain name without the terminating dot of a network host (e.g. "foo.bar.com") or "wildcard", which is a domain name prefixed with a single wildcard label (e.g. "*.foo.com"). The wildcard character '*' must appear by itself as the first DNS label and matches only a single label. You cannot have a wildcard label by itself (e.g. Host == "*"). Requests will be matched against the Host field in the following way: 1. If host is precise, the request matches this rule if the http host header is equal to Host. 2. If host is a wildcard, then the request matches this rule if the http host header is to equal to the suffix (removing the first label) of the wildcard rule. */
    @TargetField(name="host", operation="host", presence="hostPresence", schemaPath="/Ingress/spec/rules/*/host (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressRule/properties/host)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="hostItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String hostSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState hostPresence = PresenceState.ABSENT
    String getHost() { hostPresence == PresenceState.VALUE ? hostSlot : null }
    @Builder.Method void host(String supplied) {
        if (supplied == null) { nullHost(); return }
        hostSlot = supplied
        hostPresence = PresenceState.VALUE
    }
    @Builder.Method void nullHost() { throw new IllegalArgumentException("/Ingress/spec/rules/*/host (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressRule/properties/host): field is not nullable") }
    @Builder.Method void omitHost() { hostSlot = null; hostPresence = PresenceState.ABSENT }

    /** HTTPIngressRuleValue is a list of http selectors pointing to backends. In the example: http://<host>/<path>?<searchpart> -> backend where where parts of the url correspond to RFC 3986, this resource will be used to match against everything after the last '/' and before the first '?' or '#'. */
    @TargetField(name="http", operation="http", presence="httpPresence", schemaPath="/Ingress/spec/rules/*/http (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressRuleValue)", shape=FieldShape.OBJECT, valueType=IngressHttpRule, nullable=false, required=false, itemOperation="httpItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressHttpRule httpSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState httpPresence = PresenceState.ABSENT
    IngressHttpRule getHttp() { httpPresence == PresenceState.VALUE ? httpSlot : null }
    @Builder.Method void http(@DelegatesToBuilder(IngressHttpRule) Closure<?> body) {
        if (body == null) { nullHttp(); return }
        httpSlot(body)
        httpPresence = PresenceState.VALUE
    }
    @Builder.Method void nullHttp() { throw new IllegalArgumentException("/Ingress/spec/rules/*/http (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressRuleValue): field is not nullable") }
    @Builder.Method void omitHttp() { httpSlot = null; httpPresence = PresenceState.ABSENT }

}
